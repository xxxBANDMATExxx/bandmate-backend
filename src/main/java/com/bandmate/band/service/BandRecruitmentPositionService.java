package com.bandmate.band.service;

import java.util.List;
import org.springframework.stereotype.Service;
import com.bandmate.band.dto.BandRecruitmentPositionRequestDTO;
import com.bandmate.band.dto.BandRecruitmentPositionResponseDTO;
import com.bandmate.band.mapper.BandRecruitmentPositionMapper;

@Service
public class BandRecruitmentPositionService {

    private final BandRecruitmentPositionMapper mapper;

    public BandRecruitmentPositionService(BandRecruitmentPositionMapper mapper) {
        this.mapper = mapper;
    }

    // 1️⃣ 모집포지션 추가
    public void addPosition(BandRecruitmentPositionRequestDTO dto) {
        mapper.insertPosition(dto);
    }

    // 2️⃣ 특정 모집글의 포지션 조회
    public List<BandRecruitmentPositionResponseDTO> getPositions(Long bandRcrmtPostNo) {
        return mapper.selectByRecruitmentPostNo(bandRcrmtPostNo);
    }

    // 3️⃣ 특정 모집포지션 삭제
    public void deletePosition(Long rcrmtPositionId) {
        mapper.deleteById(rcrmtPositionId);
    }
}
