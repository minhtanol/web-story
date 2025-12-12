package com.ai.chat;

import java.util.Objects;

/**
 * Wrapper client đơn giản — cung cấp builder như code ban đầu của bạn.
 */
public class ChatClient {

    private final ChatModel chatModel;
    private final SimpleChatOptions defaultOptions;

    private ChatClient(ChatModel chatModel, SimpleChatOptions defaultOptions) {
        this.chatModel = Objects.requireNonNull(chatModel);
        this.defaultOptions = defaultOptions;
    }

    public static Builder builder(ChatModel chatModel) {
        return new Builder(chatModel);
    }

    public String ask(String prompt) {
        return chatModel.chat(prompt, defaultOptions);
    }

    public static class Builder {
        private final ChatModel chatModel;
        private SimpleChatOptions defaultOptions = SimpleChatOptions.builder().build();

        public Builder(ChatModel chatModel) {
            this.chatModel = chatModel;
        }

        public Builder defaultOptions(SimpleChatOptions options) {
            this.defaultOptions = options;
            return this;
        }

        public ChatClient build() {
            return new ChatClient(chatModel, defaultOptions);
        }
    }
}
