package com.bandmate.band.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;

import com.bandmate.band.entity.BandMember; 

@Mapper
public interface BandMbrMapper {

    // 밴드-회원 등록하기
    void insertBandMember(BandMember bandMember);

    // 특정 밴드의 회원 목록 조회
    List<BandMember> selectBandMembers(Long bandId);

    // 밴드-회원 상태 업데이트 (가입상태 변경)
    void updateBandMemberStatus(BandMember bandMember);
}
