package com.bandmate.file.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FileResponseDTO {
    private String fileIdx;
    private String orginalFileName;
    private String storageFileName;
    private String filePath;
    private Long fileSize;
    private String fileUrl;
}