package com.ai.controller.api;

import com.ai.dto.ApiResponse;
import com.ai.service.FileStorageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Slf4j
@RestController
@RequestMapping("/api/files")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class FileController {

    private final FileStorageService fileStorageService;

    @PostMapping("/upload")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<String>> uploadFile(@RequestParam("file") MultipartFile file) {
        try {
            String fileUrl = fileStorageService.storeFile(file);
            return ResponseEntity.ok(ApiResponse.success("File uploaded successfully", fileUrl));
        } catch (Exception e) {
            log.error("File upload failed", e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("File upload failed: " + e.getMessage()));
        }
    }

    @PostMapping("/upload-cover")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<String>> uploadCoverImage(@RequestParam("image") MultipartFile imageFile) {
        try {
            String imageUrl = fileStorageService.storeCoverImage(imageFile);
            return ResponseEntity.ok(ApiResponse.success("Cover image uploaded", imageUrl));
        } catch (Exception e) {
            log.error("Cover image upload failed", e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Cover image upload failed: " + e.getMessage()));
        }
    }

    @GetMapping("/download/{filename:.+}")
    public ResponseEntity<byte[]> downloadFile(@PathVariable String filename) {
        try {
            byte[] fileContent = fileStorageService.loadFile(filename);

            String contentType = Files.probeContentType(Paths.get(filename));
            if (contentType == null) {
                contentType = "application/octet-stream";
            }

            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                    .body(fileContent);
        } catch (Exception e) {
            log.error("File download failed", e);
            return ResponseEntity.notFound().build();
        }
    }
}
