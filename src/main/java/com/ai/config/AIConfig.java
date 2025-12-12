//package com.ai.config;
//
//import com.ai.chat.ChatClient;
//import com.ai.chat.ChatModel;
//import com.ai.chat.CustomOpenAiChatModel;
//import com.ai.chat.SimpleChatOptions;
//import org.springframework.beans.factory.annotation.Qualifier;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.context.annotation.Primary;
//import org.springframework.web.client.RestTemplate;
//
///**
// * Lưu ý: mình chuyển các lớp ChatClient / ChatModel / OpenAiChatModel -> package com.ai.chat
// * để có bản stub/ wrapper đơn giản, tránh lỗi "Cannot resolve symbol".
// *
// * Nếu bạn cài được dependency chính xác của Spring AI, bạn có thể xóa các lớp stub và dùng
// * các class chính thức từ thư viện.
// */
//@Configuration
//public class AIConfig {
//
//    @Value("${spring.ai.openai.api-key:}")
//    private String openaiApiKey;
//
//    @Value("${spring.ai.openai.base-url:https://api.openai.com/v1}")
//    private String openaiBaseUrl;
//
//    @Value("${spring.ai.openai.chat.options.model:gpt-4-turbo-preview}")
//    private String openaiModel;
//
//    @Value("${spring.ai.deepseek.api-key:}")
//    private String deepseekApiKey;
//
//    @Value("${spring.ai.deepseek.base-url:https://api.deepseek.com}")
//    private String deepseekBaseUrl;
//
//    @Value("${spring.ai.deepseek.chat.options.model:deepseek-chat}")
//    private String deepseekModel;
//
//    // Primary ChatClient using OpenAI (wrapper nội bộ)
//    @Bean
//    @Primary
//    public ChatClient chatClient(@Qualifier("openAiChatModel") ChatModel chatModel) {
//        return ChatClient.builder(chatModel)
//                .defaultOptions(SimpleChatOptions.builder()
//                        .model(openaiModel)
//                        .temperature(0.7)
//                        .maxTokens(2000)
//                        .build())
//                .build();
//    }
//
//    // DeepSeek ChatClient
//    @Bean(name = "deepSeekChatClient")
//    public ChatClient deepSeekChatClient(@Qualifier("deepSeekChatModel") ChatModel chatModel) {
//        return ChatClient.builder(chatModel)
//                .defaultOptions(SimpleChatOptions.builder()
//                        .model(deepseekModel)
//                        .temperature(0.7)
//                        .maxTokens(2000)
//                        .build())
//                .build();
//    }
//
//    // OpenAI ChatModel (wrapper nội bộ)
//    @Bean(name = "openAiChatModel")
//    @Primary
//    public ChatModel openAiChatModel() {
//        // Thực tế nên truyền OpenAiApi / RestClient thật sự ở đây.
//        // Ở bản stub này ta dùng RestTemplate cơ bản để lưu cấu hình.
//        RestTemplate restTemplate = new RestTemplate();
//        // Bạn có thể cấu hình interceptor để thêm header Authorization nếu cần.
//        return new CustomOpenAiChatModel(restTemplate, SimpleChatOptions.builder()
//                .model(openaiModel)
//                .temperature(0.7)
//                .maxTokens(2000)
//                .build());
//    }
//
//    // DeepSeek ChatModel (wrapper nội bộ)
//    @Bean(name = "deepSeekChatModel")
//    public ChatModel deepSeekChatModel() {
//        RestTemplate restTemplate = new RestTemplate();
//        return new CustomOpenAiChatModel(restTemplate, SimpleChatOptions.builder()
//                .model(deepseekModel)
//                .temperature(0.7)
//                .maxTokens(2000)
//                .build());
//    }
//
//    // ChatClient for story analysis (can use either provider)
//    @Bean(name = "storyAnalysisChatClient")
//    public ChatClient storyAnalysisChatClient(@Qualifier("openAiChatModel") ChatModel chatModel) {
//        return ChatClient.builder(chatModel)
//                .defaultOptions(SimpleChatOptions.builder()
//                        .model(openaiModel)
//                        .temperature(0.5)
//                        .maxTokens(1000)
//                        .build())
//                .build();
//    }
//
//    // ChatClient for creative writing
//    @Bean(name = "creativeWritingChatClient")
//    public ChatClient creativeWritingChatClient(@Qualifier("openAiChatModel") ChatModel chatModel) {
//        return ChatClient.builder(chatModel)
//                .defaultOptions(SimpleChatOptions.builder()
//                        .model(openaiModel)
//                        .temperature(0.9)
//                        .maxTokens(3000)
//                        .build())
//                .build();
//    }
//}
