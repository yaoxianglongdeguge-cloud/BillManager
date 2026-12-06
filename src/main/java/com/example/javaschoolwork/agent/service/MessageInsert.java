package com.example.javaschoolwork.agent.service;

public interface MessageInsert {

    /**
     * 保存一条对话消息；保存前按阈值判断是否需要压缩上下文。
     *
     * @param trace 推理链 JSON，可为 null
     */
    int insertMessage(Long userId, Long conversationId, String role, String content, String trace);
}
