# JavaSchoolWork · AI 账单管家（源码）

对话式记账 Agent：用自然语言记账 / 改账 / 查账，能自主调用工具做消费分析，
并把每一步工具调用（参数、返回、耗时）作为「思考过程」展示在界面上。

| 项 | 版本 |
| --- | --- |
| Spring Boot | 4.1.2 |
| Spring AI | 2.0.0（OpenAI 协议，实际接 DeepSeek） |
| Java | 17 |
| 数据库 | MySQL 8.4 + MyBatis-Plus 3.5.18 |
| 前端 | 原生 HTML + CSS + JS 单文件，无任何三方依赖 |

---

## 目录结构

```
JavaSchoolWork-src/
├── pom.xml                      Maven 配置（Spring Boot / Spring AI / MyBatis-Plus / JWT）
├── mvnw / mvnw.cmd / .mvn/      Maven Wrapper，无需本地装 Maven
├── HELP.md
├── README.md                    本文件
├── deploy/                      部署相关（systemd 单元、环境变量样例、建表 SQL）
└── src/
    ├── main/
    │   ├── java/com/example/javaschoolwork/
    │   │   ├── JavaSchoolWorkApplication.java     启动类（@MapperScan 指向 mapper 包）
    │   │   ├── agent/                             ★ Agent 核心
    │   │   │   ├── controller/ChatController.java      对话接口 + 历史接口
    │   │   │   ├── service/AgentCommunite.java
    │   │   │   ├── service/MessageAssemble.java
    │   │   │   ├── service/MessageInsert.java
    │   │   │   ├── service/Compress.java
    │   │   │   ├── service/impl/AgentCommuniteImpl.java   ★ 主链路：组装 prompt + 工具 + 轨迹
    │   │   │   ├── service/impl/MessageAssembleImpl.java  系统提示词 / 历史 / 摘要 / 画像
    │   │   │   ├── service/impl/MessageInsertImpl.java    异步落库 + 触发压缩
    │   │   │   ├── service/impl/CompressImpl.java         超长对话摘要压缩
    │   │   │   ├── toolcontext/AgentExchange.java         通过 ToolContext 传 userId 等可信上下文
    │   │   │   ├── tools/BillTools.java                   ★ 记账 / 查账 / 改账 / 删账（4 个工具）
    │   │   │   ├── tools/BillAnalysisTools.java           ★ 结构 / TopN / 趋势 / 异常 / 渠道 / 预测（6 个工具）
    │   │   │   ├── tools/ProfileTools.java                ★ 长期偏好的记住 / 查看 / 删除（3 个工具）
    │   │   │   ├── tools/BillItem.java                    工具入参 record
    │   │   │   └── trace/AgentTrace.java                  ★ 轨迹容器
    │   │   │       trace/TracingToolCallback.java         ★ 零侵入采集工具调用
    │   │   ├── billinformation/               账单查询与统计（REST + DTO + 聚合实现）
    │   │   ├── conversationmanage/            会话管理（按用户自增 conversation_id）
    │   │   ├── config/                        AiConfig（ChatClient Bean）/ WebConfig（拦截器注册）
    │   │   ├── entity/                        Bill / User / ChatMessage / SessionSummary / UserProfile / Conversation
    │   │   ├── infra/                         JWTUtil / LoginInterceptor / Result 统一返回
    │   │   ├── mapper/                        MyBatis Mapper（含统计 SQL）
    │   │   ├── userlogin/                     注册 / 登录（BCrypt）
    │   │   └── vision/                        ★ 识图：视觉模型把截图转成结构化账目
    │   └── resources/
    │       ├── application.properties        数据源 / AI / JWT / 识图配置（敏感项用占位符）
    │       ├── prompts/butler-system.txt     ★ 管家「账单管家」人设与铁律
    │       ├── prompts/vision-receipt.txt    ★ 识图提示词（要求只输出 JSON）
    │       └── static/
    │           ├── index.html                ★ 新前端（三栏 + 思考过程 + 图表 + 语音）
    │           └── legacy.html               旧版前端留档
    └── test/java/.../JavaSchoolWorkApplicationTests.java
```

---

## 一、后端

### 1.1 包职责

| 包 | 职责 | 关键类 |
| --- | --- | --- |
| `agent` | Agent 主链路、提示词装配、工具、轨迹、记忆 | `AgentCommuniteImpl`、`BillTools`、`BillAnalysisTools`、`TracingToolCallback` |
| `billinformation` | 账单分页查询与统计聚合 | `BillQueryController`、`BillserviceImpl` |
| `conversationmanage` | 会话列表 / 新建 / 最新 | `ManageImpl` |
| `userlogin` | 注册、登录、BCrypt 校验 | `AuthController`、`UserServiceImpl` |
| `vision` | 图片 → 结构化账目（视觉模型 + JSON 解析） | `VisionService`、`ImageChatController` |
| `infra` | JWT 签发校验、登录拦截器、统一返回 | `JWTUtil`、`LoginInterceptor`、`Result` |
| `mapper` / `entity` | 持久层 | `BillMapper` 等 |

### 1.2 一次对话的完整链路

```
前端 POST /api/chat {message, conversationId}
  → LoginInterceptor 解析 JWT，把 userId 放进 request
  → ChatController
  → AgentCommuniteImpl.tellToAgent(userId, cid, message)
       ├─ MessageAssembleImpl.getSystemPrompt()   人设 + 用户画像 + 摘要 + 当天日期
       ├─ MessageAssembleImpl.getHistoryMessage() 最近 N 条未压缩历史（默认 40，可配）
       ├─ pickTools()                             提供 10 个工具
       ├─ MethodToolCallbackProvider              生成 ToolCallback[]
       ├─ 每个 callback 包一层 TracingToolCallback  ← 轨迹采集
       ├─ spec.toolContext({exchange, trace})     工具里拿 userId / 写轨迹
       └─ spec.call()  ← Spring AI 自动 do-while 工具调用循环
  → 模型决定调用工具 → 工具读写 MySQL → 结果回灌模型 → 得到最终结论
  → USER / ASSISTANT 两条消息落库（ASSISTANT 带 trace JSON）
  → 返回 {reply, trace}
```

### 1.3 工具清单（13 个）

| 工具 | 类型 | 职责 |
| --- | --- | --- |
| `recordBills` | 写 | 批量入账（金额 / 分类 / 渠道 / 日期） |
| `queryBills` | 读 | 按日期区间 + 分类查明细，返回带 `[id=N]` 的账目 |
| `updateBill` | 写 | 按 id 改金额 / 分类 / 渠道 / 日期（校验归属） |
| `deleteBill` | 写 | 按 id 删除（校验归属） |
| `analyzeBills` | 分析 | 分类占比、周末/工作日、上下半月、环比 |
| `findTopExpenses` | 分析 | 月度最大 N 笔及占比 |
| `findSpendingTrend` | 分析 | 近 N 个月走势与涨跌判断 |
| `findAnomalies` | 分析 | 日均 3 倍 / 单笔均值 4 倍双阈值找异常 |
| `getChannelStats` | 分析 | 支付渠道分布 |
| `predictMonthEnd` | 分析 | 按月至今日均线性外推月底总额 |
| `rememberPreference` | 偏好 | 记住长期习惯（默认渠道 / 饮食 / 通勤 / 消费风格 / 称呼） |
| `listPreferences` | 偏好 | 查看已记录的偏好 |
| `forgetPreference` | 偏好 | 删除某项偏好 |

所有工具都通过 `ToolContext` 取 `AgentExchange`（userId / conversationId / 原话），
**userId 一律以服务端 JWT 为准**，不信任模型传入的参数。

### 1.4 推理链采集（零侵入）

Spring AI 的工具循环不对外暴露中间步骤，这里用装饰器补齐：

```java
ToolCallback[] callbacks = MethodToolCallbackProvider.builder()
        .toolObjects(billTools, billAnalysisTools)
        .build().getToolCallbacks();

for (int i = 0; i < callbacks.length; i++) {
    traced[i] = new TracingToolCallback(callbacks[i], trace);   // 记录 名称/入参/返回/耗时
}
spec.tools((Object[]) traced);
```

- `AgentTrace`：线程安全的步骤列表，可序列化成 JSON
- `TracingToolCallback`：在 `call()` 前后打点，异常也记录
- 结果随回复返回给前端，同时写入 `chat_message.trace`，刷新后仍可展开

### 1.4.1 写操作可靠性守卫（重要）

大模型存在「只回复"记好了"却不调用工具」的问题，且在多轮对话中会自我模仿放大。
服务端加了三层兜底：

1. **意图判定**：用户发言含金额（阿拉伯数字或中文数字）+ 消费动词，且不是查询类问题（"花了多少/统计/明细…"）→ 判定为写意图
2. **强制重试**：未检测到写工具调用时，用 `tool_choice` 强制模型调用 `recordBills`（temperature 降到 0）
3. **只追问、不猜测**：重试后仍未调用工具，就直接向用户追问（「没拿到确定的金额和分类，怕记错，你再说清楚点」），**服务端绝不自己解析入账**——宁可少记一笔，也不记一笔模棱两可的账

配套改动：`spring.ai.openai.chat.options.temperature` 默认降到 **0.2**（可用 `AI_TEMPERATURE` 覆盖），
显著降低工具调用抖动。

### 1.5 记忆机制

| 机制 | 实现 |
| --- | --- |
| 短期记忆 | `chat_message` 最近 40 条未压缩消息拼进 prompt |
| 长期压缩 | 未压缩消息达到阈值（默认 60，可配）→ `CompressImpl` 调模型把最早的一批（默认 30 条，可配）压缩成摘要写入 `session_summary` |
| 用户画像 | `user_profile` 键值表，由 `rememberPreference` 写入，每次对话注入系统提示词 |
| 默认渠道生效 | `recordBills` 用户没说渠道时，自动读取画像里的 `default.channel` |
| 会话隔离 | 复合主键 `(user_id, conversation_id)` |

### 1.6 鉴权

- 登录签发 JWT（`JWTUtil`，HS256，24h）
- `LoginInterceptor` 拦 `/api/bill/**`、`/api/chat/**`、`/api/conversation/**`、`/api/voice/**`
- 放行 `/api/auth/**`
- 控制器用 `@RequestAttribute("userId")` 取当前用户

### 1.7 图片识别（拍照记账）

DeepSeek 是纯文本模型，不能看图。所以采用**双模型分工**：视觉模型负责"看"，Agent 负责"记"。

```
前端选择 / 拖拽 / 粘贴一张图（≤8MB，JPG/PNG/WebP/GIF）
  → POST /api/chat/image (multipart: file + message + conversationId)
  → VisionServiceImpl 调 OpenAI 兼容视觉接口（默认硅基流动 Qwen3-VL-8B-Instruct）
       图片转 base64 data-url，配 prompt 要求严格输出 JSON
  → 解析出 [{amount, category, channel, date, merchant, confidence}]
  → 拼成一句"（图片识别结果）帮我记进账本：- 餐饮 38 元，微信，2026-12-06"
  → 交给原有 Agent 走 recordBills 工具入账（复用去重/校验/轨迹）
  → 返回 {reply, trace, recognized, conversationId}
```

设计要点：

- **不把图片交给 DeepSeek**：只传结构化文本，主链路和工具完全复用
- **必须复述**：识别结果会在前端单独展示一张小卡片，用户能一眼核对再确认
- **不存原图**：只保留识别出的账目，减少磁盘占用与隐私风险（历史对话里不显示缩略图）
- **失败可降级**：认不出金额时直接回复"没找到能记账的信息"，不会瞎记
- **自动查重**：同用户 + 同金额 + 同日期视为同一笔，同一张图发两次只会记一次，第二次直接告知「已经记过了」

### 1.8 偏好记忆（长期习惯）

用户说「我一般都用支付宝」「我不吃辣」这类长期习惯时，不是普通闲聊，需要真正写进画像：

```
用户：我一般都用支付宝
  → rememberPreference(key=default.channel, value=支付宝)   → 写 user_profile
  → 之后说"今天午饭26"，模型没提渠道
  → recordBills 读画像 → channel 自动填支付宝
```

三个工具与固定 key：

| key | 含义 |
| --- | --- |
| `default.channel` | 默认支付渠道（只允许 微信/支付宝/银行卡/现金） |
| `diet.habit` | 饮食习惯 |
| `commute.habit` | 通勤习惯 |
| `spending.style` | 消费风格 |
| `nickname.preferred` | 希望被怎么称呼 |

配套守卫：检测到"偏好类表达"但模型只回了文字没调工具时，用 `tool_choice` 强制调用
`rememberPreference / listPreferences / forgetPreference`，保证"嘴上答应"不会变成"没记住"。

### 1.9 时间感知（当前日期）

模型容易把"昨天"算成去年同一天，所以时间做了三层保障：

1. **系统提示词开头 + 结尾各重申一次**当前时间，精确到分钟并带星期：
   `【当前时间】2026-12-06 14:32（星期日）。这是系统提供的真实时间……绝对不要自己推算年份。`
2. **工具描述引导**：`recordBills` 的 `date` 字段，用户说"今天/昨天/前天/上周"时让模型留空，交给服务端推算
3. **服务端确定性推算**：`BillTools.dateFromText()` 直接按用户原话关键字得出日期（今天 / 昨天 / 前天 / 上周），
   并对模型传入的日期做合理性校验（未来日期、一年多以前 → 落到今天）

---

## 二、前端

`src/main/resources/static/index.html` 单文件，1617 行，无构建、无 CDN。

| 模块 | 实现要点 |
| --- | --- |
| 布局 | 会话栏 / 聊天区 / 数据面板三栏，窄屏自动折叠成抽屉 |
| 思考过程 | `<details>` 折叠时间线，展示工具名、参数摘要、返回预览、耗时 |
| 消息渲染 | 轻量 markdown（列表/加粗）+ 金额金色高亮 + 百分比高亮 + 打字机效果 |
| 图表 | 纯手写 SVG：环形图（分类）、面积图（每日）、进度条（渠道） |
| 图片识别 | 按钮 / 拖拽 / 粘贴上传，顶部预览条，气泡内显示缩略图，识别结果单独成卡片 |
| 数据面板 | 本月概览 / 分类结构 / 每日支出 / 渠道 / 最近账单 / 月份切换（近 12 个月） |
| 交互 | Enter 发送、Shift+Enter 换行、Esc 关抽屉、toast 提示、骨架与空状态 |

---

## 三、接口一览

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| POST | `/api/auth/register` | 注册 |
| POST | `/api/auth/login` | 登录，返回 `{token, userId, nickname}` |
| GET | `/api/conversation/list` | 会话 id 列表 |
| POST | `/api/conversation/create` | 新建会话（每用户自增 id） |
| GET | `/api/conversation/latest` | 最新会话 id |
| POST | `/api/chat` | `{message, conversationId}` → `{reply, trace}` |
| GET | `/api/chat/history?conversationId=` | 历史消息（含 trace） |
| POST | `/api/chat/image` | multipart `file`(图片) + `message` + `conversationId` → `{reply, trace, recognized, conversationId}` |
| GET | `/api/bill/list` | 分页查账（startDate/endDate/category/page/size） |
| GET | `/api/bill/stats/overview` | 月度概览（总额/笔数/日均/预测/环比） |
| GET | `/api/bill/stats/monthly` | 分类结构 |
| GET | `/api/bill/stats/daily` | 每日支出 |
| GET | `/api/bill/stats/channel` | 渠道分布 |

统计类接口均支持可选 `month=yyyy-MM`。

---

## 四、数据库表

| 表 | 主键 | 说明 |
| --- | --- | --- |
| `user` | id | 账号、BCrypt 密码、昵称 |
| `bill` | id | 账单（user_id、amount、category、channel、record_time、raw_text） |
| `conversation` | (user_id, conversation_id) | 会话注册表，用于生成每用户自增 id |
| `chat_message` | id | 消息（role、content、summarized、**trace**、create_time） |
| `session_summary` | (user_id, conversation_id) | 压缩摘要 + covered_until_id |
| `user_profile` | (user_id, key_name) | 用户画像键值 |

建表脚本见 `deploy/schema.sql`（含新增的 4 张表）。

---

## 五、配置

配置集中在 `src/main/resources/application.properties`。**敏感项一律用占位符、不设默认值**：

```properties
spring.datasource.username=${DB_USER}
spring.datasource.password=${DB_PASS}
spring.ai.openai.api-key=${AI_API_KEY}
app.vision.api-key=${VISION_API_KEY}
app.jwt.secret=${JWT_SECRET}
```

### 5.1 必填（缺任一项，应用启动直接失败）

| 环境变量 | 用途 |
| --- | --- |
| `DB_USER` | 数据库账号 |
| `DB_PASS` | 数据库密码 |
| `JWT_SECRET` | JWT HS256 签名密钥（建议 64 位随机串） |
| `AI_API_KEY` | 大模型 API Key |
| `VISION_API_KEY` | 视觉模型 API Key（识图用） |

缺变量时启动会立即失败：

```
PlaceholderResolutionException: Could not resolve placeholder 'JWT_SECRET' in value "${JWT_SECRET}"
```

**这是有意设计**：宁可起不来，也不要带着"默认密码 / 默认密钥"跑起来。

### 5.2 可选（有默认值，不涉及账号密码）

| 配置 | 环境变量 | 默认值 |
| --- | --- | --- |
| `spring.datasource.url` | `DB_HOST` `DB_PORT` `DB_NAME` | `10.66.66.2` / `3306` / `JavaSchoolWork` |
| `spring.ai.openai.base-url` | `AI_BASE_URL` | `https://api.deepseek.com`（**必须带 `/v1`**，Spring AI 2.0 只拼 `/chat/completions`） |
| `spring.ai.openai.chat.options.model` | `AI_MODEL` | `deepseek-chat` |
| `spring.ai.openai.chat.options.temperature` | `AI_TEMPERATURE` | `0.2` |
| `app.vision.base-url` | `VISION_BASE_URL` | `https://api.siliconflow.cn` |
| `app.vision.model` | `VISION_MODEL` | `Qwen/Qwen3-VL-8B-Instruct` |
| `app.jwt.expiration` | `JWT_EXPIRATION` | `86400000`（24 小时） |
| `agent.history.window-size` | `AGENT_HISTORY_WINDOW` | `40`（每次带入模型的历史消息条数） |
| `agent.compress.threshold` | `AGENT_COMPRESS_THRESHOLD` | `60`（未压缩消息达到多少条触发压缩） |
| `agent.compress.batch-size` | `AGENT_COMPRESS_BATCH` | `30`（每次压缩多少条） |
| `spring.servlet.multipart.*` | — | 上传 10MB / 请求 12MB |

### 5.3 环境变量文件

```bash
cp deploy/ai.env.example ai.env
vim ai.env          # 填 5 个必填项
chmod 600 ai.env    # 只允许属主读写
```

由 systemd 的 `EnvironmentFile=` 加载（见 `deploy/javaschoolwork-agent.service`）。

---

## 六、运行

### 本地

```bash
./mvnw -DskipTests package
java -jar target/JavaSchoolWork-0.0.1-SNAPSHOT.jar --server.port=8080
```

需要：JDK 17+、MySQL 8、5 个必填环境变量（见「五、配置」），否则启动会失败。

### 服务器（本次部署形态）

```bash
java -jar app.jar --server.port=5172 --server.address=0.0.0.0
```

- systemd 用户服务：`deploy/javaschoolwork-agent.service`
- 环境变量文件：`deploy/ai.env.example`（`chmod 600`）
- 内网穿透：`deploy/frpc-jizhang.service`（SakuraFrp frpc 托管单条隧道）

---

## 八、移动端 App（Capacitor 套壳）

项目提供 Capacitor 外壳，可打包成 iOS（IPA）与 Android（APK）安装包。
App 内不打包页面，启动时直接加载线上地址，因此**改网页不用重新发版**。

| 产物 | 生成方式 | 说明 |
| --- | --- | --- |
| `BillManager-unsigned.ipa` | GitHub Actions（macOS runner） | 未签名，需用爱思助手签名安装 |
| `BillManager-debug.apk` | GitHub Actions（ubuntu runner） | 已用调试证书签名，可直接安装 |

产物会以 GitHub Release 形式发布，手机浏览器打开
<https://github.com/yaoxianglongdeguge-cloud/BillManager/releases/latest>
即可直接下载 APK 安装，无需登录。

```bash
# 触发构建：仓库 Actions 页面手动 Run workflow
# 或推送 mobile/ 目录下的改动自动触发
```

详细步骤（含爱思助手签名、权限信任、7 天有效期处理）见 [mobile/README.md](mobile/README.md)。


## 七、已知限制

1. **无主动性**：不会主动提醒超支，需要用户发起对话
2. **无长期目标**：跨会话不维持「我在攒钱」这类目标
3. **工具全量下发**：每轮都提供 10 个工具，未做检索式筛选（可靠性优先）
4. **预测是线性外推**：未做季节性/置信区间，数据不足时仅供参考
5. **识图依赖外部视觉模型**：离线不可用；小票褶皱/反光可能读错金额，需人工核对
6. **单实例**：会话 id 由 `MAX+1` 生成，并发建会话靠主键冲突重试兜底
