package com.bandmate.commoncode.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ComtnBbs {
    
    private Long postNo;              // 게시글 번호 (PK)
    private String postTtl;           // 제목
    private String postCn;            // 내용
    private Long wrtrMbrId;           // 작성자 회원 ID
    private String bbsSeCd;           // 게시판 구분 코드
    private LocalDateTime frstRegDt;  // 최초 등록일시
    private Integer inqCnt;           // 조회수
    private LocalDateTime lastMdfcnDt; // 최종 수정일시
}