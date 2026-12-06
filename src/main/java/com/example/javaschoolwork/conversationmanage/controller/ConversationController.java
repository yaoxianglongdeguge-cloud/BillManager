package com.example.javaschoolwork.conversationmanage.controller;

import com.example.javaschoolwork.conversationmanage.service.Manage;
import com.example.javaschoolwork.infra.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/conversation")
public class ConversationController {

    @Autowired
    Manage manage;

    @GetMapping("/list")
    public Result list(@RequestAttribute("userId") Long userId) {
        return manage.getConversationIds(userId);
    }

    @PostMapping("/create")
    public Result create(@RequestAttribute("userId") Long userId) {
        return manage.createConversation(userId);
    }

    @GetMapping("/latest")
    public Result latest(@RequestAttribute("userId") Long userId) {
        Long latest = manage.getLatestConversationId(userId);
        if (latest == null) {
            return manage.createConversation(userId);
        }
        return Result.ok(latest);
    }

}
