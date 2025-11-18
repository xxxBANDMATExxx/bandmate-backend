package com.bandmate.performance.dto;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Data;

@Data
public class PerformanceRequestDTO {
    
    private String postTtl;                     // 제목
    private String postCn;                      // 내용
    private String eventPlcAddr;                // 주소
    private String eventPlcDtlAddr;             // 상세주소
    
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime eventBgngDt;          // 시작일시
    
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime eventEndDt;           // 종료일시
    
    private Integer eventFeeAmt;                // 입장료
    private String genreCd;                     // 장르코드
    private List<MultipartFile> images;         // 이미지 파일들
}