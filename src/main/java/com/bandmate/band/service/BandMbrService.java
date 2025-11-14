package com.bandmate.band.service;

import java.util.List;

import org.springframework.stereotype.Service;
import com.bandmate.band.entity.BandMember;
import com.bandmate.band.mapper.BandMbrMapper;

@Service
public class BandMbrService {

    private final BandMbrMapper bandMbrMapper;

    public BandMbrService(BandMbrMapper bandMbrMapper) {
        this.bandMbrMapper = bandMbrMapper;
    }

    // 1. 밴드 회원 등록
    public void createBandMember(BandMember bandMember) {
        bandMbrMapper.insertBandMember(bandMember);
    }

    // 2. 특정 밴드 회원 목록 조회
    public List<BandMember> getBandMembers(Long bandId) {
        return bandMbrMapper.selectBandMembers(bandId);
    }

    // 3. 가입 상태 변경
    public void changeBandMemberStatus(BandMember bandMember) {
        bandMbrMapper.updateBandMemberStatus(bandMember);
    }
}
