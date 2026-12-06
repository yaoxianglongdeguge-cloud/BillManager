package com.example.javaschoolwork.vision.service.impl;

import com.example.javaschoolwork.vision.service.VisionService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class VisionServiceImpl implements VisionService {

    private final RestClient rest;
    private final String model;
    private final ObjectMapper mapper = new ObjectMapper();
    private final String promptTemplate;

    public VisionServiceImpl(@Value("${app.vision.base-url}") String baseUrl,
                             @Value("${app.vision.api-key}") String apiKey,
                             @Value("${app.vision.model}") String model,
                             @Value("classpath:prompts/vision-receipt.txt") Resource prompt) {
        this.rest = RestClient.builder()
                .baseUrl(baseUrl)
                .defaultHeader("Authorization", "Bearer " + apiKey)
                .build();
        this.model = model;
        try {
            this.promptTemplate = prompt.getContentAsString(StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException("读取识图提示词失败", e);
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<Map<String, Object>> recognize(byte[] imageBytes, String contentType, String userText) {

        String mime = (contentType == null || contentType.isBlank()) ? "image/jpeg" : contentType;
        String dataUrl = "data:" + mime + ";base64," + Base64.getEncoder().encodeToString(imageBytes);

        String prompt = promptTemplate.replace("{date}", LocalDate.now().toString());
        if (userText != null && !userText.isBlank()) {
            prompt = prompt + "\n\n用户附言（可用于判断这是哪一类消费）：" + userText;
        }

        Map<String, Object> textPart = new HashMap<>();
        textPart.put("type", "text");
        textPart.put("text", prompt);

        Map<String, Object> imageUrl = new HashMap<>();
        imageUrl.put("url", dataUrl);

        Map<String, Object> imagePart = new HashMap<>();
        imagePart.put("type", "image_url");
        imagePart.put("image_url", imageUrl);

        Map<String, Object> systemMsg = new HashMap<>();
        systemMsg.put("role", "system");
        systemMsg.put("content", "你是账单识别助手，只输出 JSON。");

        Map<String, Object> userMsg = new HashMap<>();
        userMsg.put("role", "user");
        userMsg.put("content", List.of(textPart, imagePart));

        Map<String, Object> body = new HashMap<>();
        body.put("model", model);
        body.put("temperature", 0.1);
        body.put("max_tokens", 900);
        body.put("messages", List.of(systemMsg, userMsg));

        long started = System.currentTimeMillis();
        Map<String, Object> resp = rest.post()
                .uri("/v1/chat/completions")
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .body(Map.class);

        String content = extractContent(resp);
        log.info("识图完成 model={} 耗时={}ms 原始输出={}",
                model, System.currentTimeMillis() - started,
                content == null ? "null" : content.replace("\n", " ").substring(0, Math.min(400, content.replace("\n", " ").length())));

        return parseItems(content);
    }

    @SuppressWarnings("unchecked")
    private String extractContent(Map<String, Object> resp) {

        if (resp == null) {
            return null;
        }
        Object choicesObj = resp.get("choices");
        if (!(choicesObj instanceof List<?> choices) || choices.isEmpty()) {
            return null;
        }
        Object first = choices.get(0);
        if (!(first instanceof Map<?, ?> choice)) {
            return null;
        }
        Object messageObj = choice.get("message");
        if (!(messageObj instanceof Map<?, ?> message)) {
            return null;
        }
        Object content = message.get("content");
        return content == null ? null : content.toString();
    }

    private List<Map<String, Object>> parseItems(String content) {

        List<Map<String, Object>> items = new ArrayList<>();
        if (content == null || content.isBlank()) {
            return items;
        }

        String json = stripFence(content);

        try {
            JsonNode root = mapper.readTree(json);
            JsonNode arr = root.isArray() ? root : root.get("items");
            if (arr == null || !arr.isArray()) {
                return items;
            }
            for (JsonNode node : arr) {
                Map<String, Object> item = new HashMap<>();
                item.put("amount", node.path("amount").asDouble(0));
                item.put("category", node.path("category").asText("其他"));
                item.put("channel", node.path("channel").asText(""));
                item.put("date", node.path("date").asText(""));
                item.put("merchant", node.path("merchant").asText(""));
                item.put("confidence", node.path("confidence").asDouble(0.5));
                if (Double.parseDouble(String.valueOf(item.get("amount"))) > 0) {
                    items.add(item);
                }
            }
        } catch (Exception e) {
            log.warn("识图结果解析失败，原始内容={}", content);
        }

        return items;
    }

    private String stripFence(String content) {

        String s = content.trim();
        if (s.startsWith("```")) {
            int firstLine = s.indexOf('\n');
            s = firstLine > 0 ? s.substring(firstLine + 1) : s;
            int fence = s.lastIndexOf("```");
            if (fence >= 0) {
                s = s.substring(0, fence);
            }
        }
        int left = s.indexOf('{');
        int right = s.lastIndexOf('}');
        if (left >= 0 && right > left) {
            s = s.substring(left, right + 1);
        }
        return s.trim();
    }
}
