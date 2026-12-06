package com.example.javaschoolwork.agent.service.impl;

import com.example.javaschoolwork.agent.service.MessageAssemble;
import com.example.javaschoolwork.entity.ChatMessage;
import com.example.javaschoolwork.entity.UserProfile;
import com.example.javaschoolwork.mapper.ChatMessageMapper;
import com.example.javaschoolwork.mapper.SessionSummaryMapper;
import com.example.javaschoolwork.mapper.UserProfileMapper;
import jakarta.annotation.PostConstruct;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class MessageAssembleImpl implements MessageAssemble {

    /** 每次带入模型的历史消息条数，可通过 agent.history.window-size 配置 */
    @Value("${agent.history.window-size:40}")
    private int historyWindowSize;

    @Autowired
    public UserProfileMapper userProfileMapper;

    @Autowired
    public SessionSummaryMapper sessionSummaryMapper;

    @Autowired
    public ChatMessageMapper chatMessageMapper;

    @Value("classpath:prompts/butler-system.txt")
    public Resource roleResource;

    private String role;

    @PostConstruct
    public void init() throws IOException {
        this.role = roleResource.getContentAsString(StandardCharsets.UTF_8);
    }


    @Override
    public String getSystemPrompt(Long userId, Long conversationId) {

        StringBuilder sb = new StringBuilder();

        // 每轮都在系统层重申当前时间
        String reminder = buildTimeReminder();
        sb.append(reminder).append("\n\n");

        sb.append(getRole().replace("{date}", buildDateWithWeekday()));

        String profile = getUserProfile(userId);
        if (profile != null && !profile.isBlank()) {
            sb.append("\n\n【你了解的这位用户】\n").append(profile);
        }

        String summary = getSummay(userId, conversationId);
        if (summary != null && !summary.isBlank()) {
            sb.append("\n\n【前情摘要（更早的对话，已压缩）】\n").append(summary);
        }

        // 结尾再提醒一次
        sb.append("\n\n").append(reminder);

        return sb.toString();
    }

    private String buildDateWithWeekday() {

        java.time.LocalDate today = java.time.LocalDate.now();
        String weekday = today.getDayOfWeek()
                .getDisplayName(java.time.format.TextStyle.FULL, java.util.Locale.CHINA);
        return today + "（" + weekday + "）";
    }

    private String buildTimeReminder() {

        java.time.LocalDateTime now = java.time.LocalDateTime.now();
        String weekday = now.getDayOfWeek()
                .getDisplayName(java.time.format.TextStyle.FULL, java.util.Locale.CHINA);

        return "【当前时间】" + now.format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
                + "（" + weekday + "）。\n"
                + "这是系统提供的真实时间。凡是推算「今天 / 昨天 / 前天 / 上周 / 这个月 / 今年」等相对日期，"
                + "一律以这个时间为基准，绝对不要自己推算年份。";
    }

    @Override
    public List<Message> getHistoryMessage(Long userId,Long conversationId){

        List<Message> history = new ArrayList<>();

        List<ChatMessage> list = getChatMessage(userId,conversationId);
        for (ChatMessage c : list) {
            if (c.getContent() == null || c.getContent().isBlank()) {
                continue;
            }

            Message message = switch (c.getRole()) {
                case "USER"      -> new UserMessage(c.getContent());
                case "ASSISTANT" -> new AssistantMessage(c.getContent());
                default          -> null;
            };

            if (message != null) {
                history.add(message);
            }
        }

        return history;
    }

    private String getRole(){
        return this.role;
    }

    private String getUserProfile(Long userId){
        List<UserProfile> userProfileList;
        try{
            userProfileList = userProfileMapper.selectByUserId(userId);
        }catch (Exception e){
            return "";
        }
        if (userProfileList == null || userProfileList.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for(UserProfile u : userProfileList){
            sb.append("- ").append(u.getKeyName()).append(": ").append(u.getValue()).append("\n");
        }

        return sb.toString();
    }

    public String getSummay(Long userId,Long conversastionId){
        String summary = null;
        try{
            summary = sessionSummaryMapper.findSummary(userId,conversastionId);
        }catch (Exception e){

        }
        return summary;
    }

    private List<ChatMessage> getChatMessage(Long userId,Long conversationId){
        List<ChatMessage> chatMessageList = null;
        try{
            chatMessageList = chatMessageMapper.selectRecentUnsummarized(userId,conversationId,historyWindowSize);
        }catch (Exception e){

        }

        return chatMessageList;
    }

}
