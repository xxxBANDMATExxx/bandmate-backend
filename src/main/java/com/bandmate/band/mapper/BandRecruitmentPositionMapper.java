package com.bandmate.band.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import com.bandmate.band.dto.BandRecruitmentPositionRequestDTO;
import com.bandmate.band.dto.BandRecruitmentPositionResponseDTO;

@Mapper
public interface BandRecruitmentPositionMapper {

    // 1️⃣ 모집포지션 추가
    void insertPosition(BandRecruitmentPositionRequestDTO dto);

    // 2️⃣ 특정 모집글의 포지션 조회
    List<BandRecruitmentPositionResponseDTO> selectByRecruitmentPostNo(Long bandRcrmtPostNo);

    // 3️⃣ 특정 모집포지션 삭제
    void deleteById(Long rcrmtPositionId);
}
