package com.ai.chat;

/**
 * Interface đơn giản cho ChatModel.
 * Bạn có thể mở rộng theo API thực tế của provider.
 */
public interface ChatModel {
    /**
     * Gửi một prompt và nhận về response dạng String (stub).
     */
    String chat(String prompt, SimpleChatOptions options);
}
