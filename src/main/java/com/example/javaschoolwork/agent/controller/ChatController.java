package com.example.javaschoolwork.agent.controller;

import com.example.javaschoolwork.agent.service.AgentCommunite;
import com.example.javaschoolwork.conversationmanage.service.Manage;
import com.example.javaschoolwork.entity.ChatMessage;
import com.example.javaschoolwork.infra.Result;
import com.example.javaschoolwork.mapper.ChatMessageMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    @Autowired
    AgentCommunite agentCommunite;

    @Autowired
    Manage manage;

    @Autowired
    ChatMessageMapper chatMessageMapper;

    @PostMapping
    public Result chat(@RequestAttribute("userId") Long userId,
                       @RequestBody Map<String, Object> req) {

        Object messageObj = req.get("message");
        String message = messageObj == null ? "" : messageObj.toString().trim();
        if (message.isEmpty()) {
            return Result.fail("消息不能为空");
        }

        Object conversationObj = req.get("conversationId");
        Long conversationId = null;

        if (conversationObj == null || conversationObj.toString().isBlank()) {
            Object created = manage.createConversation(userId).getData();
            if (created == null) {
                return Result.fail("创建会话失败");
            }
            conversationId = Long.valueOf(created.toString());
        } else {
            conversationId = Long.valueOf(conversationObj.toString());
        }

        return agentCommunite.tellToAgent(userId, conversationId, message);
    }

    @GetMapping("/history")
    public Result history(@RequestAttribute("userId") Long userId,
                          @RequestParam Long conversationId) {

        List<ChatMessage> rows = chatMessageMapper.selectAllByConversation(userId, conversationId);

        List<Map<String, Object>> data = new ArrayList<>();
        if (rows != null) {
            for (ChatMessage row : rows) {
                if (row.getContent() == null || row.getContent().isBlank()) {
                    continue;
                }
                if (!"USER".equals(row.getRole()) && !"ASSISTANT".equals(row.getRole())) {
                    continue;
                }
                Map<String, Object> item = new HashMap<>();
                item.put("role", row.getRole());
                item.put("content", row.getContent());
                item.put("createTime", row.getCreateTime());
                item.put("trace", row.getTrace());
                data.add(item);
            }
        }
        return Result.ok(data);
    }

}
