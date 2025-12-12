//package com.ai.job;
//
//import com.ai.service.QdrantService;
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//import org.quartz.Job;
//import org.quartz.JobExecutionContext;
//import org.quartz.JobExecutionException;
//import org.springframework.stereotype.Component;
//
//@Slf4j
//@Component
//@RequiredArgsConstructor
//public class QdrantMaintenanceJob implements Job {
//
//    private final QdrantService qdrantService;
//
//    @Override
//    public void execute(JobExecutionContext context) throws JobExecutionException {
//        log.info("Starting Qdrant Maintenance Job...");
//
//        try {
//            // Get Qdrant statistics
//            var stats = qdrantService.getQdrantStats();
//            log.info("Qdrant Stats: {}", stats);
//
//            // Optional: Optimize collection
//            // qdrantService.optimizeCollection();
//
//            log.info("Qdrant Maintenance Job completed.");
//
//        } catch (Exception e) {
//            log.error("Error in Qdrant Maintenance Job", e);
//            throw new JobExecutionException(e);
//        }
//    }
//}
