//package com.ai.config;
//
//
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//
//@Slf4j
//@Configuration
//public class QdrantConfig {
//
//    @Value("${spring.ai.vectorstore.qdrant.host:localhost}")
//    private String host;
//
//    @Value("${spring.ai.vectorstore.qdrant.port:6334}")
//    private int grpcPort;
//
//    @Value("${spring.ai.vectorstore.qdrant.http-port:6333}")
//    private int httpPort;
//
//    @Value("${spring.ai.vectorstore.qdrant.collection-name:story_vectors}")
//    private String collectionName;
//
//    @Value("${spring.ai.vectorstore.qdrant.use-tls:false}")
//    private boolean useTls;
//
//    @Value("${spring.ai.vectorstore.qdrant.api-key:}")
//    private String apiKey;
//
//    @Value("${spring.ai.vectorstore.qdrant.timeout-seconds:30}")
//    private int timeoutSeconds;
//
//    @Bean
//    public QdrantVectorStore vectorStore() {
//        try {
//            QdrantVectorStoreConfig config = QdrantVectorStoreConfig.builder()
//                    .host(host)
//                    .port(httpPort) // Use HTTP port for Spring AI
//                    .collectionName(collectionName)
//                    .useTls(useTls)
//                    .apiKey(apiKey)
//                    .build();
//
//            QdrantVectorStore vectorStore = new QdrantVectorStore(config);
//
//            // Initialize collection if needed
//            initializeCollection(vectorStore);
//
//            log.info("Qdrant Vector Store initialized successfully");
//            return vectorStore;
//
//        } catch (Exception e) {
//            log.error("Failed to initialize Qdrant Vector Store", e);
//            throw new RuntimeException("Qdrant initialization failed", e);
//        }
//    }
//
//    @Bean
//    public QdrantClient qdrantClient() {
//        try {
//            QdrantGrpcClient grpcClient = QdrantGrpcClient.newBuilder(host, grpcPort, useTls)
//                    .build();
//
//            return new QdrantClient.Builder(grpcClient)
//                    .withExecutorService(Executors.newFixedThreadPool(4))
//                    .withTimeout(timeoutSeconds)
//                    .build();
//
//        } catch (Exception e) {
//            log.error("Failed to create Qdrant client", e);
//            return null;
//        }
//    }
//
//    private void initializeCollection(QdrantVectorStore vectorStore) {
//        try {
//            // Check if collection exists
//            boolean collectionExists = vectorStore.getCollections().contains(collectionName);
//
//            if (!collectionExists) {
//                log.info("Creating Qdrant collection: {}", collectionName);
//                // Collection will be created automatically on first use
//            } else {
//                log.info("Qdrant collection already exists: {}", collectionName);
//            }
//
//        } catch (Exception e) {
//            log.warn("Could not check collection existence: {}", e.getMessage());
//        }
//    }
//}