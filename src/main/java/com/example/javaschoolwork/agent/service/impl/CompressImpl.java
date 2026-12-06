package com.example.javaschoolwork.agent.service.impl;

import com.example.javaschoolwork.agent.service.Compress;
import com.example.javaschoolwork.agent.service.MessageAssemble;
import com.example.javaschoolwork.entity.ChatMessage;
import com.example.javaschoolwork.mapper.ChatMessageMapper;
import com.example.javaschoolwork.mapper.SessionSummaryMapper;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class CompressImpl implements Compress {

    /** 每次压缩多少条消息，可通过 agent.compress.batch-size 配置 */
    @Value("${agent.compress.batch-size:30}")
    private int compressionNum;

    @Autowired
    ChatMessageMapper chatMessageMapper;
    @Autowired
    SessionSummaryMapper sessionSummaryMapper;
    @Autowired
    MessageAssemble messageAssemble;

    @Autowired
    ChatModel chatModel;

    @Transactional
    public int compress(Long userId, Long conversationId){
        String oldSummary = messageAssemble.getSummay(userId,conversationId);
        List<ChatMessage> rows = getUnSummaryChatMessage(userId,conversationId);
        if (rows == null || rows.isEmpty()) {
            return 0;
        }
        String response = summarize(oldSummary,rows);

        // 摘要覆盖到本批最后一条消息的 id（水位），首次压缩时还没有摘要记录
        long lastId = rows.get(rows.size() - 1).getId();

        sessionSummaryMapper.upsert(userId,conversationId,response,lastId);
        chatMessageMapper.markSummarized(userId,conversationId,lastId);

        return rows.size();
    }

    private String summarize(String oldSummary, List<ChatMessage> rows) {
        List<Message> prompt = new ArrayList<>();
        prompt.add(new SystemMessage("""
            你是一个对话压缩器。请把【已有摘要】和下面的对话合并成一份新摘要。

            要求：
            1. 输出 150 字以内，直接给正文，不要任何前缀或解释。
            2. 必须保留：用户的偏好、承诺、财务目标、关键事实、未完成的事。
            3. 可以丢弃：寒暄、已完成操作的细节、重复内容。
            4. 已有摘要里的事实不能凭空删除，除非被新对话明确推翻。
            5. 用第三人称客观叙述（"用户提到过…"），不要用祈使句。

            【已有摘要】
            %s
            """.formatted(
                (oldSummary == null || oldSummary.isBlank()) ? "（无）" : oldSummary)));

        for (ChatMessage c : rows) {
            if (c.getContent() == null || c.getContent().isBlank()) continue;

            if ("USER".equals(c.getRole())) {
                prompt.add(new UserMessage(c.getContent()));
            } else if ("ASSISTANT".equals(c.getRole())) {
                prompt.add(new AssistantMessage(c.getContent()));
            }
        }

        prompt.add(new UserMessage("请输出合并后的新摘要，150 字以内，只要正文。"));

        return chatModel.call(new Prompt(prompt))
                .getResult()
                .getOutput()
                .getText();
    }

    private List<ChatMessage> getUnSummaryChatMessage(Long userId,Long conversationId){
        List<ChatMessage> chatMessageList = null;
        try{
            chatMessageList = chatMessageMapper.selectOldestUnsummarized(userId,conversationId,compressionNum);
        }catch (Exception e){
            return new ArrayList<>();
        }

        return chatMessageList == null ? new ArrayList<>() : chatMessageList;
    }

}
