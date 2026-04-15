package com.zhangrichard.where.dto;

import java.util.List;

public record ChatRequest(List<ChatMessage> messages) {

    public record ChatMessage(String role, String content) {}
}
