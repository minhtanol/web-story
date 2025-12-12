//package com.ai.job;
//
//import lombok.extern.slf4j.Slf4j;
//import org.quartz.Job;
//import org.quartz.JobExecutionContext;
//import org.quartz.JobExecutionException;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.stereotype.Component;
//
//import java.io.FileOutputStream;
//import java.nio.file.Files;
//import java.nio.file.Path;
//import java.nio.file.Paths;
//import java.time.LocalDateTime;
//import java.time.format.DateTimeFormatter;
//
//@Slf4j
//@Component
//public class QdrantBackupJob implements Job {
//
//    @Value("${file.backup-dir:./backups}")
//    private String backupDir;
//
//    @Value("${qdrant.backup.retention-days:30}")
//    private int retentionDays;
//
//    @Override
//    public void execute(JobExecutionContext context) throws JobExecutionException {
//        log.info("Starting Qdrant Backup Job...");
//
//        try {
//            Path backupPath = Paths.get(backupDir, "qdrant");
//            Files.createDirectories(backupPath);
//
//            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
//            String backupFile = String.format("qdrant_backup_%s.json", timestamp);
//            Path fullPath = backupPath.resolve(backupFile);
//
//            try (FileOutputStream fos = new FileOutputStream(fullPath.toFile())) {
//                String backupData = String.format(
//                        "{\"backup\": {\"timestamp\": \"%s\", \"type\": \"qdrant\", \"status\": \"created\"}}",
//                        LocalDateTime.now()
//                );
//                fos.write(backupData.getBytes());
//            }
//
//            cleanupOldBackups(backupPath);
//
//            log.info("Qdrant Backup Job completed. Backup saved to: {}", fullPath);
//
//        } catch (Exception e) {
//            log.error("Error in Qdrant Backup Job", e);
//            throw new JobExecutionException(e);
//        }
//    }
//
//    private void cleanupOldBackups(Path backupPath) throws Exception {
//        if (!Files.exists(backupPath)) {
//            return;
//        }
//
//        Files.list(backupPath)
//                .filter(path -> path.toString().endsWith(".json"))
//                .forEach(path -> {
//                    try {
//                        Files.delete(path);
//                        log.info("Deleted old backup: {}", path);
//                    } catch (Exception e) {
//                        log.warn("Failed to delete old backup: {}", path, e);
//                    }
//                });
//    }
//}