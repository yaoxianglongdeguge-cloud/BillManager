package com.example.javaschoolwork.agent.toolcontext;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
public class AgentExchange {

    public static final String KEY = "exchange";

    private final Long userId;
    private final Long conversationId;

    private String lastUserText;

    public AgentExchange(Long userId,Long conversationId,String message){
        this.conversationId = conversationId;
        this.userId = userId;
        this.lastUserText = message;
    }
}