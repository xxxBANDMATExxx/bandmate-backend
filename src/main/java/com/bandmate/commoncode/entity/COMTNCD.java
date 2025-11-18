package com.bandmate.commoncode.entity;

import java.time.LocalDateTime;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 공통코드 테이블 엔티티
 * 테이블명: COMTNCD
 */
@Getter
@Setter
@NoArgsConstructor
public class COMTNCD {

    // 공통코드 (PK)
    private String commonCode;
    
    // 공통그룹코드 (PK)
    private String commonGroupCode;
    
    // 공통코드명
    private String commonCodeName;
    
    // 공통코드 사용여부 (Y/N)
    private String commonCodeUseYn;
    
    // 공통코드 등록일자
    private LocalDateTime commonCodeRegisterYmd;
}
