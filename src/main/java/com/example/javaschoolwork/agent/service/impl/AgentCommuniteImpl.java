package com.example.javaschoolwork.agent.service.impl;

import com.example.javaschoolwork.infra.Result;
import com.example.javaschoolwork.agent.service.AgentCommunite;
import com.example.javaschoolwork.agent.service.MessageInsert;
import com.example.javaschoolwork.agent.service.MessageAssemble;
import com.example.javaschoolwork.agent.toolcontext.AgentExchange;
import com.example.javaschoolwork.agent.tools.BillAnalysisTools;
import com.example.javaschoolwork.agent.tools.BillTools;
import com.example.javaschoolwork.agent.tools.ProfileTools;
import com.example.javaschoolwork.agent.trace.AgentTrace;
import com.example.javaschoolwork.agent.trace.TracingToolCallback;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

@Slf4j
@Service
public class AgentCommuniteImpl implements AgentCommunite {

    @Autowired
    ChatClient chatClient;

    @Autowired
    MessageInsert messageInsert;

    @Autowired
    MessageAssemble messageAssemble;

    @Autowired
    BillTools billTools;

    @Autowired
    BillAnalysisTools billAnalysisTools;

    @Autowired
    ProfileTools profileTools;

    @Value("${spring.ai.openai.chat.options.model}")
    String modelName;

    @Value("${spring.ai.openai.chat.options.reasoning-effort:}")
    String reasoningEffort;


    @Override
    @Transactional
    public Result tellToAgent(Long userId, Long conversationId, String message) {

        String systemPrompt = messageAssemble.getSystemPrompt(userId,conversationId);
        List<Message> historyMessage = messageAssemble.getHistoryMessage(userId,conversationId);
        List<Object> tools = pickTools(message);

        AgentTrace trace = new AgentTrace();
        Map<String,Object> toolContext = new HashMap<>();
        toolContext.put("exchange", new AgentExchange(userId, conversationId, message));
        toolContext.put(AgentTrace.KEY, trace);

        String aiResponse;
        try {
            aiResponse = callAgent(systemPrompt, historyMessage, message, tools, toolContext, trace);

        }catch (Exception e){
            log.error("Agent 调用失败 userId={} conversationId={}", userId, conversationId, e);
            log.info("[AGENT-TRACE] {\"userId\":{},\"conversationId\":{},\"input\":{},\"steps\":{},\"error\":{}}",
                    userId, conversationId, json(message), trace.toJson(), json(e.getMessage()));
            return Result.fail("AI 服务异常：" + e.getClass().getSimpleName() + " - " + e.getMessage());
        }

        // 程序判断应当调用写的工具，或者模型声称调用了工具，但是实际没有调用，需要强制调用
        if (needsWriteTool(message, aiResponse) && !hasWriteTool(trace)) {

            log.warn("写意图但未调用工具，强制补救 userId={} input={}", userId, message);

            try {
                if (isRecordIntent(message)) {
                    // 记账意图：直接强制模型调用 recordBills，成功率高
                    aiResponse = callAgentForced("recordBills", systemPrompt, historyMessage, message,
                            tools, toolContext, trace);
                } else {
                    aiResponse = callAgent(systemPrompt + WRITE_GUARD_PROMPT,
                            historyMessage, message, tools, toolContext, trace);
                }
            } catch (Exception e) {
                log.warn("写操作重试失败 userId={} input={}", userId, message, e);
            }

            if (!hasWriteTool(trace)) {
                // 让用户表达清晰
                log.warn("模型始终未调用写入工具，改为追问用户 userId={} input={}", userId, message);
                aiResponse = "这次我没敢往账本里写——没拿到确定的金额和分类，怕记错。"
                        + "你再说清楚一点？比如「昨天午饭 32 元，微信」。";
            }
        }

        // 偏好兜底，同上
        if (looksLikePreference(message)
                && !hasAnyTool(trace, "rememberPreference", "listPreferences", "forgetPreference")) {

            String action = profileActionFor(message);
            log.warn("偏好意图但未调用工具，强制补救 userId={} input={} action={}", userId, message, action);

            try {
                aiResponse = callAgentForcedWith(action, PROFILE_GUARD_PROMPT, systemPrompt,
                        historyMessage, message, tools, toolContext, trace);
            } catch (Exception e) {
                log.warn("偏好补救失败 userId={} input={}", userId, message, e);
            }

            if (!hasAnyTool(trace, "rememberPreference", "listPreferences", "forgetPreference")) {
                log.error("偏好补救后仍未调用工具 userId={} input={}", userId, message);
                aiResponse = "这条偏好我没能存进你的画像（工具没调起来）。麻烦再说一遍，我马上记。";
            }
        }

        log.info("[AGENT-TRACE] {\"userId\":{},\"conversationId\":{},\"input\":{},\"stepCount\":{},\"steps\":{}}",
                userId, conversationId, json(message), trace.size(), trace.toJson());

        // 保存消息（内部会按阈值判断是否需要压缩上下文）
        messageInsert.insertMessage(userId, conversationId, "USER", message, null);
        messageInsert.insertMessage(userId, conversationId, "ASSISTANT", aiResponse, trace.toJson());

        Map<String, Object> data = new HashMap<>();
        data.put("reply", aiResponse);
        data.put("trace", trace.getSteps());
        return Result.ok(data);
    }

    private static final String WRITE_GUARD_PROMPT = """

            【强制约束】
            本次请求涉及账目写入。你必须真正调用 recordBills / updateBill / deleteBill 工具完成写入，
            再基于工具返回结果回复用户。只输出文字而不调用工具是不允许的。
            """;

    private static final String PROFILE_GUARD_PROMPT = """

            【强制约束】
            本次请求涉及用户的长期偏好。你必须真正调用 rememberPreference / listPreferences / forgetPreference
            工具完成读写，再基于工具返回结果回复用户。只输出文字而不调用工具是不允许的。
            """;

    private void attachTools(ChatClient.ChatClientRequestSpec spec, List<Object> tools,
                             Map<String, Object> toolContext, AgentTrace trace) {

        if (tools.isEmpty()) {
            return;
        }

        ToolCallback[] callbacks = MethodToolCallbackProvider.builder()
                .toolObjects(tools.toArray())
                .build()
                .getToolCallbacks();

        ToolCallback[] traced = new ToolCallback[callbacks.length];
        for (int i = 0; i < callbacks.length; i++) {
            traced[i] = new TracingToolCallback(callbacks[i], trace);
        }
        spec.tools((Object[]) traced);
        spec.toolContext(toolContext);
    }

    private String callAgent(String systemPrompt, List<Message> history, String message,
                             List<Object> tools, Map<String, Object> toolContext, AgentTrace trace) {

        ChatClient.ChatClientRequestSpec spec = chatClient.prompt()
                .system(systemPrompt)
                .messages(history)
                .user(message);

        attachTools(spec, tools, toolContext, trace);
        return spec.call().content();
    }

    private String callAgentForced(String toolName, String systemPrompt, List<Message> history, String message,
                                   List<Object> tools, Map<String, Object> toolContext, AgentTrace trace) {
        return callAgentForcedWith(toolName, WRITE_GUARD_PROMPT, systemPrompt,
                history, message, tools, toolContext, trace);
    }

    private String callAgentForcedWith(String toolName, String guardPrompt, String systemPrompt,
                                       List<Message> history, String message,
                                       List<Object> tools, Map<String, Object> toolContext, AgentTrace trace) {

        Map<String, Object> choice = new HashMap<>();
        choice.put("type", "function");
        choice.put("function", Map.of("name", toolName));

        OpenAiChatOptions.Builder builder = OpenAiChatOptions.builder()
                .model(modelName)
                .temperature(0.0)
                .toolChoice(choice);
        if (reasoningEffort != null && !reasoningEffort.isBlank()) {
            builder.reasoningEffort(reasoningEffort);
        }

        ChatClient.ChatClientRequestSpec spec = chatClient.prompt()
                .system(systemPrompt + guardPrompt)
                .messages(history)
                .user(message)
                .options(builder);

        attachTools(spec, tools, toolContext, trace);
        return spec.call().content();
    }

    /** 如果判断用户是要删除某个偏好或者只是查询就调用对应工具，否则默认调用记录偏好工具 */
    private String profileActionFor(String message) {

        if (message == null) {
            return "rememberPreference";
        }
        if (message.contains("删") || message.contains("别用") || message.contains("别记")
                || message.contains("取消") || message.contains("不要了")) {
            return "forgetPreference";
        }
        if (message.contains("偏好") && (message.contains("哪些") || message.contains("什么")
                || message.contains("查") || message.contains("有"))) {
            return "listPreferences";
        }
        return "rememberPreference";
    }

    private boolean hasAnyTool(AgentTrace trace, String... names) {

        Set<String> wanted = Set.of(names);
        for (AgentTrace.Step step : trace.getSteps()) {
            if (wanted.contains(step.tool())) {
                return true;
            }
        }
        return false;
    }

    /** 是不是在报一笔消费（决定重试时强制调 recordBills 还是只加约束提示） */
    private boolean isRecordIntent(String message) {
        return looksLikeSpending(message) && !looksLikeEditIntent(message);
    }

    /**
     * 是否需要调用写工具。
     * 触发条件（满足任一）：用户这句话像在报一笔消费；或者模型已经声称"记好了"却没调工具。
     * 查询类问题（"这个月花了多少"）一律不触发，避免误记账。
     */
    private boolean needsWriteTool(String message, String reply) {

        if (looksLikeQuery(message) || looksLikePreference(message)) {
            return false;
        }

        return looksLikeSpending(message) || claimsRecordSuccess(reply);
    }

    /** 表达长期习惯的句子，不是记账请求（"我一般都用支付宝""我不吃辣"），在后面还要判断。这里先排除 */
    private boolean looksLikePreference(String message) {

        if (message == null) {
            return false;
        }
        return Pattern.compile("我一般|我平时|我通常|我习惯|我经常|一般都|平时都|经常用|"
                + "不吃|爱吃|爱喝|爱用|常喝|常吃|常去|不喜欢|喜欢用|默认用|以后都|以后别|"
                + "记住|我的偏好|什么偏好")
                .matcher(message).find();
    }

    /**查询类问题*/
    private boolean looksLikeQuery(String message) {

        if (message == null) {
            return false;
        }
        return Pattern.compile("多少|几笔|多少笔|合计|一共|总共|统计|分析|查一下|查查|账单|明细|"
                + "趋势|占比|比例|哪个|哪些|历史|预测|预算|花了多少|花多少|结构|异常|"
                + "怎么样|如何|情况|大概|概况").matcher(message).find();
    }

    /**记账类问题*/
    private boolean looksLikeSpending(String message) {

        if (message == null || message.isBlank()) {
            return false;
        }

        // "支付宝""微信支付"里的"付"不算消费动词
        String cleaned = message.replace("支付宝", " ").replace("微信支付", " ").replace("付款方式", " ");

        // "三个月""半年""两周"是时间跨度，里面的中文数字不是金额
        cleaned = cleaned.replaceAll("[一二三四五六七八九十两几][个]?(月|年|星期|礼拜|周|天)前?", " ");
        cleaned = cleaned.replaceAll("最近|过去|这(半年|一年)", " ");

        boolean hasAmount = Pattern.compile("\\d+(\\.\\d+)?").matcher(cleaned).find()
                || Pattern.compile("[零一二三四五六七八九十百千万两]").matcher(cleaned).find();

        if (!hasAmount) {
            return false;
        }

        boolean hasVerb = Pattern.compile("记|花|买|付|充|订|交|还|消费|报销|打车|吃|喝|玩|"
                + "购|剪|洗|修|房租|水电").matcher(cleaned).find();

        return hasVerb || looksLikeEditIntent(message);
    }

    /**修改类问题*/
    private boolean looksLikeEditIntent(String message) {
        return message != null && Pattern.compile("删掉|删除|改成|修改|改一下|换成").matcher(message).find();
    }

    /**模型如果声称记录，但实际没有调用工具就会强制调用*/
    private boolean claimsRecordSuccess(String reply) {

        if (reply == null || reply.isBlank()) {
            return false;
        }
        // 只匹配"这次已经做完了"的说法；不能太宽，否则"我帮你记账"这类自我介绍会被误判
        return Pattern.compile("记好了|记上了|记下了|已记录|已经记好|已经记上|已经记进去|记进去了|"
                + "已记账|帮你记好|帮你记上|改好了|已删除|已经改好|已经改成")
                .matcher(reply).find();
    }

    /**模型是否真实调用工具*/
    private boolean hasWriteTool(AgentTrace trace) {

        for (AgentTrace.Step step : trace.getSteps()) {
            String name = step.tool();
            if ("recordBills".equals(name) || "updateBill".equals(name) || "deleteBill".equals(name)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 工具选择：账单工具 + 分析工具始终全部提供。
     */
    private List<Object> pickTools(String message){

        List<Object> tools = new ArrayList<>();

        if(message == null || message.isBlank()){
            return tools;
        }

        tools.add(billTools);
        tools.add(billAnalysisTools);
        tools.add(profileTools);

        return tools;
    }

    private static String json(String text) {
        if (text == null) {
            return "null";
        }
        StringBuilder sb = new StringBuilder("\"");
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            switch (c) {
                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                default -> {
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
                }
            }
        }
        return sb.append('"').toString();
    }

}
