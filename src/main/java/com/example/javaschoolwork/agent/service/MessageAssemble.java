package com.example.javaschoolwork.agent.service;

import org.springframework.ai.chat.messages.Message;

import java.util.List;

public interface MessageAssemble {
    public String getSystemPrompt(Long userId, Long conversationId);

    public List<Message> getHistoryMessage(Long userId, Long conversationId);

    public String getSummay(Long userId,Long conversastionId);
}
