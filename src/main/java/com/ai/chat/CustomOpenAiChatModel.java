package com.ai.chat;

import org.springframework.web.client.RestTemplate;

/**
 * Implementation đơn giản của ChatModel — dùng RestTemplate làm placeholder.
 * Trong thực tế bạn sẽ gọi OpenAiApi hoặc client chính thức ở đây.
 */
public class CustomOpenAiChatModel implements ChatModel {

    private final RestTemplate restTemplate;
    private final SimpleChatOptions options;

    public CustomOpenAiChatModel(RestTemplate restTemplate, SimpleChatOptions options) {
        this.restTemplate = restTemplate;
        this.options = options;
    }

    @Override
    public String chat(String prompt, SimpleChatOptions optionsOverride) {
        // Đây là stub: chỉ trả về chuỗi mô phỏng.
        // Thay thế bằng call tới OpenAI/OpenAIApi thật (với api-key, url, body, v.v.)
        SimpleChatOptions used = optionsOverride != null ? optionsOverride : this.options;
        return "Stub response from model=" + used.getModel() + " for prompt: " + prompt;
    }
}
