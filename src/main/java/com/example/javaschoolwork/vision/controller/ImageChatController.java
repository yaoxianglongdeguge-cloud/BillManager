package com.example.javaschoolwork.vision.controller;

import com.example.javaschoolwork.agent.service.AgentCommunite;
import com.example.javaschoolwork.conversationmanage.service.Manage;
import com.example.javaschoolwork.infra.Result;
import com.example.javaschoolwork.mapper.BillMapper;
import com.example.javaschoolwork.vision.service.VisionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

@Slf4j
@RestController
@RequestMapping("/api/chat")
public class ImageChatController {

    private static final Set<String> ALLOWED = Set.of("image/jpeg", "image/png", "image/webp", "image/gif");

    private static final long MAX_BYTES = 8L * 1024 * 1024;

    @Autowired
    AgentCommunite agentCommunite;

    @Autowired
    Manage manage;

    @Autowired
    VisionService visionService;

    @Autowired
    BillMapper billMapper;

    @PostMapping("/image")
    public Result chatWithImage(@RequestAttribute("userId") Long userId,
                                @RequestParam("file") MultipartFile file,
                                @RequestParam(required = false) String message,
                                @RequestParam(required = false) String conversationId) {

        if (file == null || file.isEmpty()) {
            return Result.fail("没有收到图片");
        }
        if (file.getSize() > MAX_BYTES) {
            return Result.fail("图片太大，请压缩到 8MB 以内");
        }

        String type = file.getContentType() == null ? "" : file.getContentType().toLowerCase(Locale.ROOT);
        if (!ALLOWED.contains(type)) {
            return Result.fail("只支持 JPG / PNG / WebP / GIF");
        }

        List<Map<String, Object>> items;
        try {
            items = visionService.recognize(file.getBytes(), type, message);
        } catch (Exception e) {
            log.error("图片识别失败 userId={}", userId, e);
            return Result.fail("图片识别失败：" + e.getMessage());
        }

        if (items == null || items.isEmpty()) {
            Map<String, Object> empty = new HashMap<>();
            empty.put("reply", "这张图里我没找到能记账的信息（金额或商户看不清）。"
                    + "换张清楚点的截图，或者直接跟我说花了多少。");
            empty.put("trace", List.of());
            empty.put("recognized", List.of());
            return Result.ok(empty);
        }

        long cid;
        try {
            if (conversationId == null || conversationId.isBlank()) {
                Object created = manage.createConversation(userId).getData();
                if (created == null) {
                    return Result.fail("创建会话失败");
                }
                cid = Long.parseLong(created.toString());
            } else {
                cid = Long.parseLong(conversationId.trim());
            }
        } catch (NumberFormatException e) {
            return Result.fail("会话编号不合法");
        }

        // 查重：同用户 + 同金额 + 同日期 视为同一笔账，避免同一张图发两次记两笔
        List<Map<String, Object>> fresh = new ArrayList<>();
        int duplicate = 0;
        for (Map<String, Object> item : items) {
            BigDecimal amount = toAmount(item);
            String date = text(item, "date");
            if (date.isBlank()) {
                date = LocalDate.now().toString();
            }
            boolean dup;
            try {
                dup = amount != null && billMapper.countSameBill(userId, amount, date) > 0;
            } catch (Exception e) {
                log.warn("识图查重失败 userId={}", userId, e);
                dup = false;
            }
            if (dup) {
                duplicate++;
            } else {
                fresh.add(item);
            }
        }

        if (fresh.isEmpty()) {
            Map<String, Object> out = new HashMap<>();
            out.put("reply", "这张图里的 " + duplicate + " 笔账好像已经记过了（金额和日期都对得上），我就不重复记了。"
                    + "要是确实漏了，跟我说一声我补上。");
            out.put("trace", List.of());
            out.put("recognized", items);
            out.put("duplicated", duplicate);
            return Result.ok(out);
        }

        String instruction = buildInstruction(fresh, message);
        if (duplicate > 0) {
            instruction = instruction + "\n（另外有 " + duplicate + " 笔和已有账目重复，已自动跳过，不用再记。）";
        }

        Result result = agentCommunite.tellToAgent(userId, cid, instruction);
        if (!Boolean.TRUE.equals(result.getSuccess())) {
            return result;
        }

        Map<String, Object> data = new LinkedHashMap<>();
        if (result.getData() instanceof Map<?, ?> returned) {
            returned.forEach((k, v) -> data.put(String.valueOf(k), v));
        }
        data.put("recognized", fresh);
        data.put("duplicated", duplicate);
        data.put("conversationId", cid);
        return Result.ok(data);
    }

    private BigDecimal toAmount(Map<String, Object> item) {
        Object value = item.get("amount");
        if (value instanceof Number number) {
            return BigDecimal.valueOf(number.doubleValue());
        }
        try {
            return new BigDecimal(String.valueOf(value));
        } catch (Exception e) {
            return null;
        }
    }

    private String buildInstruction(List<Map<String, Object>> items, String userText) {

        StringBuilder sb = new StringBuilder();

        if (userText != null && !userText.isBlank()) {
            sb.append(userText.trim()).append("\n");
        }
        sb.append("（图片识别结果）帮我记进账本：\n");

        for (Map<String, Object> item : items) {
            sb.append("- ").append(text(item, "category")).append(" ")
                    .append(text(item, "amount")).append(" 元");

            String channel = text(item, "channel");
            if (!channel.isBlank()) {
                sb.append("，").append(channel);
            }
            String date = text(item, "date");
            if (!date.isBlank()) {
                sb.append("，").append(date);
            }
            String merchant = text(item, "merchant");
            if (!merchant.isBlank()) {
                sb.append("（").append(merchant).append("）");
            }
            sb.append("\n");
        }

        sb.append("请调用 recordBills 完成入账，然后复述给我，并点评一下这笔消费。");
        return sb.toString();
    }

    private String text(Map<String, Object> item, String key) {

        Object value = item.get(key);
        if (value == null) {
            return "";
        }
        if (value instanceof Double number) {
            return number == Math.floor(number)
                    ? String.valueOf(number.longValue())
                    : String.valueOf(number);
        }
        return value.toString().trim();
    }
}
