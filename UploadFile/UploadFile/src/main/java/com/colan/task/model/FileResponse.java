package com.colan.task.model;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class FileResponse {
    private String fileName;
    private String downloadUrl;
    private String fileType;
    private String fileSize;
    private String message;
    
    
    
}