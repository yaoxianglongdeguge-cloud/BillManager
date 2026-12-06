package com.example.javaschoolwork.conversationmanage.service.impl;

import com.example.javaschoolwork.conversationmanage.service.Manage;
import com.example.javaschoolwork.infra.Result;
import com.example.javaschoolwork.mapper.ConversationMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class ManageImpl implements Manage {

    private static final int MAX_RETRY = 3;

    @Autowired
    ConversationMapper conversationMapper;

    @Override
    public Result getConversationIds(Long userId) {
        if (userId == null) {
            return Result.fail("用户ID不能为空");
        }
        List<Long> ids = conversationMapper.selectConversationIds(userId);
        if (ids == null) {
            ids = new ArrayList<>();
        }
        return Result.ok(ids);
    }

    @Override
    public Result createConversation(Long userId) {
        if (userId == null) {
            return Result.fail("用户ID不能为空");
        }
        for (int attempt = 0; attempt < MAX_RETRY; attempt++) {
            Long latest = conversationMapper.selectMaxConversationId(userId);
            Long next = (latest == null) ? 1L : latest + 1L;
            try {
                conversationMapper.insert(userId, next);
                return Result.ok(next);
            } catch (DataIntegrityViolationException ignored) {
            }
        }
        return Result.fail("创建会话失败，请重试");
    }

    @Override
    public Long getLatestConversationId(Long userId) {
        if (userId == null) {
            return null;
        }
        return conversationMapper.selectMaxConversationId(userId);
    }

}
