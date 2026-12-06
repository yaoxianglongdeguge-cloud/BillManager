package com.example.javaschoolwork.agent.service.impl;

import com.example.javaschoolwork.agent.service.Compress;
import com.example.javaschoolwork.agent.service.MessageInsert;
import com.example.javaschoolwork.entity.ChatMessage;
import com.example.javaschoolwork.mapper.ChatMessageMapper;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

@Service
public class MessageInsertImpl implements MessageInsert {

    /** 未压缩消息达到多少条时触发压缩，可通过 agent.compress.threshold 配置 */
    @Value("${agent.compress.threshold:60}")
    private int compressionThreshold;

    private final ThreadPoolExecutor compressor = new ThreadPoolExecutor(
            2,
            4,
            0L,
            TimeUnit.MILLISECONDS,
            new LinkedBlockingQueue<>(200),
            r -> {
                Thread t = new Thread(r, "compress-" + System.nanoTime());
                t.setDaemon(true);
                return t;
            },
            new ThreadPoolExecutor.CallerRunsPolicy()
    );

    @Autowired
    ChatMessageMapper chatMessageMapper;
    @Autowired
    Compress compress;

    @Override
    @Transactional
    public int insertMessage(Long userId, Long conversationId, String role, String content, String trace) {

        // 未压缩消息积攒到阈值时，异步把最早的一批压缩成摘要
        int hadMessage = chatMessageMapper.countUnsummarized(userId, conversationId);
        if (hadMessage >= compressionThreshold) {
            compressor.execute(() -> compress.compress(userId, conversationId));
        }

        ChatMessage chatMessage = new ChatMessage();
        chatMessage.setContent(content);
        chatMessage.setConversationId(conversationId);
        chatMessage.setUserId(userId);
        chatMessage.setRole(role);
        chatMessage.setTrace(trace);

        chatMessageMapper.insert(chatMessage);

        return 1;
    }

}
