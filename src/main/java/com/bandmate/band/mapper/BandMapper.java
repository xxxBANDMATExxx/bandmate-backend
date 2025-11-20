package com.bandmate.band.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.bandmate.band.entity.Band;
import com.bandmate.band.entity.BandGenre;
import com.bandmate.band.entity.BandJoinAply;
import com.bandmate.band.entity.BandMember;
import com.bandmate.band.entity.BandRcrmtBbs;
import com.bandmate.band.entity.RcrmtPosition;

@Mapper
public interface BandMapper {

    // ========================================
    // 기존 밴드 생성 관련 메서드
    // ========================================
    
    void insertBand(Band band);
    void updateBandProfileImage(@Param("bandId") Long bandId, @Param("rprsFileIdx") String rprsFileIdx);
    void insertBandMember(BandMember bandMember);
    void insertBandGenre(BandGenre bandGenre);

    // ========================================
    // 내 밴드 목록 조회
    // ========================================
    
    List<BandRcrmtBbs> selectMyMasterBands(@Param("mbrId") Long mbrId);

    // ========================================
    // 밴드 모집글 관련 메서드
    // ========================================
    
    void insertComtnBbs(BandRcrmtBbs bandRcrmtBbs);
    void insertBandRcrmtBbs(BandRcrmtBbs bandRcrmtBbs);
    void insertRcrmtPosition(RcrmtPosition position);
    
    List<BandRcrmtBbs> selectBandRecruitList(
        @Param("genreCd") String genreCd,
        @Param("regionCd") String regionCd,
        @Param("positionCd") String positionCd
    );
    
    BandRcrmtBbs selectBandRecruitById(@Param("bandRcrmtPostNo") Long bandRcrmtPostNo);
    List<String> selectPositionsByRecruitId(@Param("bandRcrmtPostNo") Long bandRcrmtPostNo);
    
    void updateComtnBbs(BandRcrmtBbs bandRcrmtBbs);
    void updateBandRcrmtBbs(BandRcrmtBbs bandRcrmtBbs);
    void deleteRcrmtPositions(@Param("bandRcrmtPostNo") Long bandRcrmtPostNo);
    
    void deleteRcrmtPositionsByPostNo(@Param("bandRcrmtPostNo") Long bandRcrmtPostNo);
    void deleteBandRcrmtBbs(@Param("bandRcrmtPostNo") Long bandRcrmtPostNo);
    void deleteComtnBbsByPostNo(@Param("postNo") Long postNo);
    
    boolean checkBandMasterPermission(@Param("bandId") Long bandId, @Param("mbrId") Long mbrId);

    // ========================================
    // 밴드 가입 신청 관련 메서드
    // ========================================
    
    void insertBandJoinApply(BandJoinAply bandJoinAply);
    
    List<BandJoinAply> selectMyApplications(
        @Param("mbrId") Long mbrId,
        @Param("status") String status
    );
    
    BandJoinAply selectBandJoinApplyById(@Param("bandJoinAplySn") Long bandJoinAplySn);
    
    void updateBandJoinApply(BandJoinAply bandJoinAply);
    
    void cancelBandJoinApply(@Param("bandJoinAplySn") Long bandJoinAplySn);
}