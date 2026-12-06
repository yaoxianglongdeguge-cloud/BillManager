package com.example.javaschoolwork.conversationmanage.service;

import com.example.javaschoolwork.infra.Result;

public interface Manage {

    public Result getConversationIds(Long userId);

    public Result createConversation(Long userId);

    public Long getLatestConversationId(Long userId);

}
