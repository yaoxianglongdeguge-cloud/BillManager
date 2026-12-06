package com.example.javaschoolwork.agent.tools;

import com.example.javaschoolwork.agent.toolcontext.AgentExchange;
import com.example.javaschoolwork.mapper.UserProfileMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class ProfileTools {

    /** 允许的偏好项，key 固定这些，避免模型乱造 key 污染画像 */
    private static final Map<String, String> ALLOWED = new LinkedHashMap<>();

    static {
        ALLOWED.put("default.channel", "默认支付渠道（值只能是：微信/支付宝/银行卡/现金）");
        ALLOWED.put("diet.habit", "饮食习惯，例如：不吃辣、爱喝奶茶、常点外卖");
        ALLOWED.put("commute.habit", "通勤习惯，例如：坐地铁、骑共享单车、开车");
        ALLOWED.put("spending.style", "消费风格，例如：月初宽松月末紧、爱冲动消费");
        ALLOWED.put("nickname.preferred", "希望被怎么称呼");
    }

    private final UserProfileMapper userProfileMapper;

    @Tool(name = "rememberPreference", description = """
            当用户表达了自己的长期习惯或偏好时调用（例如"我一般都用支付宝""我不吃辣""我平时坐地铁"）。
            只记长期有效的信息，一次性的消费不要记。
            key 只能取：default.channel / diet.habit / commute.habit / spending.style / nickname.preferred
            """)
    public String rememberPreference(
            @ToolParam(description = "偏好项，只能是 default.channel / diet.habit / commute.habit / spending.style / nickname.preferred")
            String key,
            @ToolParam(description = "偏好内容，简短一句，例如 支付宝、不吃辣、坐地铁")
            String value,
            ToolContext toolContext) {

        AgentExchange exchange = exchange(toolContext);
        if (exchange == null) {
            return "内部错误：缺少用户上下文。";
        }
        if (key == null || key.isBlank() || !ALLOWED.containsKey(key.trim())) {
            return "不支持的偏好项：" + key + "。可用的有：" + String.join(" / ", ALLOWED.keySet());
        }
        if (value == null || value.isBlank()) {
            return "偏好内容不能为空。";
        }

        String k = key.trim();
        String v = value.trim();
        if (v.length() > 60) {
            v = v.substring(0, 60);
        }
        if ("default.channel".equals(k)) {
            v = v.replaceAll("[^微信支付宝银行卡现金]", "");
            if (!List.of("微信", "支付宝", "银行卡", "现金").contains(v)) {
                return "默认渠道只能是：微信 / 支付宝 / 银行卡 / 现金";
            }
        }

        userProfileMapper.upsert(exchange.getUserId(), k, v);

        log.info("记住偏好 userId={} {}={}", exchange.getUserId(), k, v);
        return "记住了：" + ALLOWED.get(k) + " → " + v + "。以后我会按这个来。";
    }

    @Tool(name = "listPreferences", description = "当需要确认用户有哪些长期偏好时调用（例如不确定默认渠道时）。")
    public String listPreferences(ToolContext toolContext) {

        AgentExchange exchange = exchange(toolContext);
        if (exchange == null) {
            return "内部错误：缺少用户上下文。";
        }

        var rows = userProfileMapper.selectByUserId(exchange.getUserId());
        if (rows == null || rows.isEmpty()) {
            return "还没有记录任何偏好。";
        }

        StringBuilder sb = new StringBuilder("已记录的偏好：\n");
        for (var row : rows) {
            String desc = ALLOWED.getOrDefault(row.getKeyName(), row.getKeyName());
            sb.append("- ").append(desc).append("：").append(row.getValue()).append("\n");
        }
        return sb.toString();
    }

    @Tool(name = "forgetPreference", description = """
            当用户说「以后别按那个来」「把这偏好删了」时调用，用于删除某项长期偏好。
            """)
    public String forgetPreference(
            @ToolParam(description = "要删除的偏好项 key")
            String key,
            ToolContext toolContext) {

        AgentExchange exchange = exchange(toolContext);
        if (exchange == null) {
            return "内部错误：缺少用户上下文。";
        }
        if (key == null || key.isBlank()) {
            return "需要告诉我删哪一项。";
        }

        int removed = userProfileMapper.deleteByKey(exchange.getUserId(), key.trim());
        log.info("删除偏好 userId={} {} removed={}", exchange.getUserId(), key, removed);
        return removed > 0 ? "已删除偏好：" + key.trim() : "没有找到这项偏好。";
    }

    private AgentExchange exchange(ToolContext toolContext) {
        if (toolContext == null || toolContext.getContext() == null) {
            return null;
        }
        Object value = toolContext.getContext().get(AgentExchange.KEY);
        return value instanceof AgentExchange agentExchange ? agentExchange : null;
    }
}
