package com.bandmate.performance.dto;

import java.time.LocalDateTime;
import java.util.List;

import com.bandmate.file.dto.FileResponseDTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PerformanceResponseDTO {
    
    private Long eventPostNo;                   // 공연 게시글 PK
    private Long postNo;                        // 게시글 PK
    private String postTtl;                     // 제목
    private String postCn;                      // 내용
    private String eventPlcAddr;                // 주소
    private String eventPlcDtlAddr;             // 상세주소
    private LocalDateTime eventBgngDt;          // 시작일시
    private LocalDateTime eventEndDt;           // 종료일시
    private Integer eventFeeAmt;                // 입장료
    private String genreCd;                     // 장르코드
    private String genreName;					// 장르이름
    private String status;
    private List<FileResponseDTO> images;       // 이미지 목록
    private Long writerMbrId;					// 게시글 작성자 아이디
    private String writerNickname;				// 게시글 작성자 닉네임
    private String writerRegion;				// 게시글 작성자 주소
}