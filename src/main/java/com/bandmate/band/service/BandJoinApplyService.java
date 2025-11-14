package com.bandmate.band.service;

import java.util.List;
import org.springframework.stereotype.Service;
import com.bandmate.band.dto.BandJoinApplyRequestDTO;
import com.bandmate.band.dto.BandJoinApplyResponseDTO;
import com.bandmate.band.mapper.BandJoinApplyMapper;

@Service
public class BandJoinApplyService {

    private final BandJoinApplyMapper mapper;

    public BandJoinApplyService(BandJoinApplyMapper mapper) {
        this.mapper = mapper;
    }

    public void addJoinApply(BandJoinApplyRequestDTO dto) {
        mapper.insertJoinApply(dto);
    }

    public List<BandJoinApplyResponseDTO> getJoinApplies(Long bandRcrmtPostNo) {
        return mapper.selectByRecruitmentPostNo(bandRcrmtPostNo);
    }

    public void deleteJoinApply(Long bandJoinAplyId) {
        mapper.deleteById(bandJoinAplyId);
    }

    public void updateJoinStatus(BandJoinApplyRequestDTO dto) {
        mapper.updateJoinStts(dto);
    }
}
