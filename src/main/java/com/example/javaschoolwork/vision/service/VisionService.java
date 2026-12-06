package com.example.javaschoolwork.vision.service;

import java.util.List;
import java.util.Map;

public interface VisionService {

    List<Map<String, Object>> recognize(byte[] imageBytes, String contentType, String userText);
}
