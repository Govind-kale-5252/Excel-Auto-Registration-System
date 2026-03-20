package com.example.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UploadResponseDto {
    
    private int totalRecords;
    private int successCount;
    private int duplicateCount;
    private String message;
}