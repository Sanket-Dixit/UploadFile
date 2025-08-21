package com.colan.task.controller;

import com.colan.task.exception.FileStorageException;
import com.colan.task.model.FileResponse;
import com.colan.task.service.FileService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/files")
@CrossOrigin("*")
@Slf4j
public class FileController {

    private final FileService fileService;

    @Value("${server.port:8080}")
    private String serverPort;

    public FileController(FileService fileService) {
        this.fileService = fileService;
    }

    // ✅ Upload API
    @PostMapping("/upload")
    public ResponseEntity<FileResponse> uploadFile(@RequestParam("file") MultipartFile file) 
    {
        try {
            String storedFileName = fileService.uploadFile(file);

            String downloadUrl = String.format("http://localhost:%s/api/files/download/%s", serverPort, storedFileName);

            FileResponse response = new FileResponse(
                    storedFileName,
                    downloadUrl,
                    file.getContentType(),
                    String.format("%.2f KB", file.getSize() / 1024.0),
                    "File uploaded successfully at " + LocalDateTime.now()
            );

            log.info("File uploaded: {}", storedFileName);

            return ResponseEntity.status(HttpStatus.CREATED).body(response);

        } catch (FileStorageException | IOException e) {
            log.error("Upload error: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new FileResponse(null, null, null, null, e.getMessage()));
        }
    }

    // ✅ Download API
    @GetMapping("/download/{filename}")
    public ResponseEntity<Resource> downloadFile(@PathVariable String filename) 
    {
        try {
            Resource resource = fileService.downloadFile(filename);

            String contentType = "application/octet-stream"; // fallback
            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            "attachment; filename=\"" + resource.getFilename() + "\"")
                    .body(resource);

        } catch (FileStorageException | IOException e) {
            log.error("Download error: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }
}
