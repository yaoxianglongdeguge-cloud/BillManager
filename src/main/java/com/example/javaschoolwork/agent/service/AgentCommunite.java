package com.example.javaschoolwork.agent.service;


import com.example.javaschoolwork.infra.Result;

public interface AgentCommunite {

    public Result tellToAgent(Long userId, Long conversationId, String message);
}
