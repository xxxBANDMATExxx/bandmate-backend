package com.bandmate.band.dto;

import java.time.LocalDateTime;
import java.util.List;
import com.bandmate.file.dto.FileResponseDTO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 밴드 모집글 응답 DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BandRecruitResponseDTO {

    private Long bandRcrmtPostNo;           // 모집글 번호
    private Long bandId;                    // 밴드 ID
    private String bandName;                // 밴드명
    private Long postNo;                    // 게시글 번호
    private String title;                   // 제목
    private String content;                 // 내용
    private List<String> positions;         // 모집 포지션 코드 리스트
    private String startAge;                // 시작 연령대
    private String endAge;                  // 종료 연령대
    private String gender;                  // 성별
    private String regionCd;                // 지역 코드
    private Long writerMbrId;               // 작성자 ID
    private String writerNickname;          // 작성자 닉네임
    private LocalDateTime regDt;            // 등록일시
    private List<FileResponseDTO> images;   // 이미지 목록
}