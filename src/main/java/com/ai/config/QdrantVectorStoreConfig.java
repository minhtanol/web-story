//package com.ai.config;
//
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//
//@Configuration
//public class QdrantVectorStoreConfig {
//
//    @Value("${spring.ai.vectorstore.qdrant.host:localhost}")
//    private String host;
//
//    @Value("${spring.ai.vectorstore.qdrant.port:6333}")
//    private int port;
//
//    @Value("${spring.ai.vectorstore.qdrant.collection-name:story_vectors}")
//    private String collectionName;
//
//    @Value("${spring.ai.vectorstore.qdrant.use-tls:false}")
//    private boolean useTls;
//
//    @Bean
//    public QdrantVectorStore vectorStore() {
//        QdrantVectorStoreConfig config = QdrantVectorStoreConfig.builder()
//                .host(host)
//                .port(port)
//                .collectionName(collectionName)
//                .useTls(useTls)
//                .build();
//
//        return new QdrantVectorStore(config);
//    }
//}