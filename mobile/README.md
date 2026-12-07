# 账单管家 · 移动端外壳（Capacitor）

把网页版"包"成一个真正的手机 App：iOS 出 IPA、Android 出 APK。
App 里不存页面，启动时直接加载线上地址，**改网页不用重新发版**。

---

## 一、这个壳是什么

```
App（壳，装一次） ──启动──▶ WKWebView / Android WebView ──▶ https://www.u4075430.nyat.app:41677
```

| 组成 | 说明 |
| --- | --- |
| `capacitor.config.json` | 配置里写死线上地址（`server.url`） |
| `www/index.html` | 加载页：显示"正在连接服务…"，连上后跳转线上地址 |
| `resources/` | 图标与启动图源文件（1024 图标、2732 启动图） |
| `ios/`、`android/` | **不提交**，由 GitHub Actions 构建时生成 |

改地址只需改 `capacitor.config.json` 里的 `server.url` 和 `www/index.html` 里的 `TARGET`。

---

## 二、怎么出安装包（不用装 Mac / Android Studio）

### 1. 触发构建

打开 GitHub 仓库 → **Actions** → 左侧选：

工作流只有一个：**Build Mobile (iOS + Android)**，里面三个 job：

| job | 产物 | 跑多久 |
| --- | --- | --- |
| `ios` | `BillManager-unsigned.ipa` | 约 2~3 分钟 |
| `android` | `BillManager-debug.apk` | 约 2~3 分钟 |
| `release` | 把两个文件挂到 **Release** | 约 20 秒 |

点 **Run workflow** → 绿色按钮。构建完有两种下载方式：

1. **手机直接下载（推荐）**：打开 <https://github.com/yaoxianglongdeguge-cloud/BillManager/releases/latest>
   → 点 `BillManager-debug.apk` 直接安装（不用登录、不用解压）
2. **Artifacts**：到那次运行页面底部下载 zip（需要登录，且要解压）

> 推送到 `mobile/` 目录也会自动触发一次。

### 2. 产物说明

| 产物 | 是否可直接装 |
| --- | --- |
| `BillManager-unsigned.ipa` | ❌ 未签名，**必须用爱思助手签名**才能装 |
| `BillManager-debug.apk` | ✅ 已用调试证书签名，可直接安装 |

---

## 三、iPhone 安装（爱思助手签名）

> 前置：Windows 电脑 + 数据线 + 普通 Apple ID（免费够用）

### 步骤

1. 电脑安装 [爱思助手](https://www.i4.cn/)；
2. 手机连电脑 → 手机上点「信任此电脑」；
3. 爱思助手顶部进入 **工具箱 → IPA 签名**；
4. **添加 IPA**：选从 GitHub 下载的 `BillManager-unsigned.ipa`；
5. **添加 Apple ID**：填你自己的 Apple ID（免费账号即可，不要开双重认证失败就换个方式）；
6. 点 **开始签名** → 成功后点 **安装到设备**；
7. 手机上打开 App，若提示"不受信任的开发者"：
   **设置 → 通用 → VPN 与设备管理 → 信任该开发者**；
8. iOS 16 及以上还需开启开发者模式：
   **设置 → 隐私与安全性 → 开发者模式 → 打开 → 重启手机**。

### 重要：7 天有效期

免费 Apple ID 签名的 App **7 天后打不开**（跟 App 内容无关，是证书过期）。
解决办法：

| 办法 | 说明 |
| --- | --- |
| 答辩前 1~2 天再签名安装 | 最省事 |
| 用 **AltStore / SideStore** | 同一 Wi-Fi 自动续签，需电脑常驻 |
| 有付费开发者账号（¥688/年） | 签名有效期 1 年，可用 TestFlight 分发 |
| **改用 PWA**（加到主屏幕） | 完全不过期、不用签名 |

---

## 四、Android 安装

1. 下载 `BillManager-debug.apk`，传到手机（微信文件传输 / 数据线 / 网盘）；
2. 点击安装 → 允许「安装未知来源应用」；
3. 打开即用，**没有有效期限制**。

---

## 五、以后怎么更新

| 你改了什么 | 手机端操作 |
| --- | --- |
| 前端页面、后端接口、提示词、模型参数 | **什么都不用做**，重开 App 即最新（壳加载的就是线上网页） |
| 图标、App 名字、启动图、原生插件 | 重新跑 Actions → 重新签名安装 |

> 也就是说：**答辩期间所有功能迭代都不用重新装 App**。

---

## 六、常见问题

| 现象 | 原因 | 解决 |
| --- | --- | --- |
| 打开白屏 / 一直"正在连接服务" | 线上地址打不开（隧道断了/域名变了） | 手机浏览器先访问 `https://www.u4075430.nyat.app:41677` 确认 |
| 提示"无法验证 App" | 证书没被信任 | 设置 → 通用 → VPN 与设备管理 → 信任 |
| 7 天后打不开 | 免费签名过期 | 重新签名安装，或改用 PWA |
| 爱思签名报错 `0xE8008015` | 证书与设备不匹配 | 换 Apple ID 重签，或换 Sideloadly 工具 |
| iOS 上无法打开相机 | 权限描述缺失 | 已在本工程 Info.plist 里补好，如仍异常请提 issue |
| Android 提示"解析包错误" | 下载不完整 | 重新下载 APK |

---

## 七、想换成自己的域名

1. 改 `capacitor.config.json`：
   - `server.url`
   - `server.allowNavigation`
2. 改 `www/index.html` 里的 `TARGET`
3. 重新跑 Actions → 重新安装

---

## 八、目录结构

```
mobile/
├── capacitor.config.json     # App 配置（包名、名字、线上地址、图标插件）
├── package.json            # Capacitor 依赖
├── www/
│   └── index.html          # 加载页（连不上时显示重试）
└── resources/
    ├── icon.png            # 1024×1024 图标源
    ├── icon-foreground.png # 安卓自适应图标前景
    ├── splash.png          # 2732×2732 启动图
    └── splash-dark.png
```

---

## 九、为什么不提交 ios/ 与 android/

这两目录由 `npx cap add` 生成，体积大且和本机环境相关。
GitHub Actions 每次构建时现场生成，保证可复现；本地若要调试，装好 Node 后：

```bash
cd mobile
npm install
npx cap add ios        # 需 macOS + Xcode 才能编译
npx cap add android    # 需 Android Studio / SDK
npx cap sync
```
