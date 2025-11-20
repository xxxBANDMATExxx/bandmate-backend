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

/**
 * 밴드 매퍼 인터페이스
 */
@Mapper
public interface BandMapper {

    // ============================================================
    // 밴드 생성
    // ============================================================
    
    void insertBand(Band band);
    void updateBandProfileImage(@Param("bandId") Long bandId, @Param("rprsFileIdx") String rprsFileIdx);
    void insertBandMember(BandMember bandMember);
    void insertBandGenre(BandGenre bandGenre);

    // ============================================================
    // 내 밴드 목록
    // ============================================================
    
    List<BandRcrmtBbs> selectMyMasterBands(@Param("mbrId") Long mbrId);
    
    List<Band> selectMyBands(Long mbrId);

    // ============================================================
    // 밴드 모집글 작성
    // ============================================================
    
    void insertComtnBbs(BandRcrmtBbs bandRcrmtBbs);
    void insertBandRcrmtBbs(BandRcrmtBbs bandRcrmtBbs);
    void insertRcrmtPosition(RcrmtPosition rcrmtPosition);

    // ============================================================
    // 밴드 모집글 조회
    // ============================================================
    
    List<BandRcrmtBbs> selectBandRecruitList(
        @Param("genreCd") String genreCd,
        @Param("regionCd") String regionCd,
        @Param("positionCd") String positionCd
    );
    
    BandRcrmtBbs selectBandRecruitById(@Param("bandRcrmtPostNo") Long bandRcrmtPostNo);
    
    List<String> selectPositionsByRecruitId(@Param("bandRcrmtPostNo") Long bandRcrmtPostNo);

    // ============================================================
    // 밴드 모집글 수정
    // ============================================================
    
    void updateComtnBbs(BandRcrmtBbs bandRcrmtBbs);
    void updateBandRcrmtBbs(BandRcrmtBbs bandRcrmtBbs);
    void deleteRcrmtPositions(@Param("bandRcrmtPostNo") Long bandRcrmtPostNo);

    // ============================================================
    // 밴드 모집글 삭제
    // ============================================================
    
    void deleteRcrmtPositionsByPostNo(@Param("bandRcrmtPostNo") Long bandRcrmtPostNo);
    void deleteBandRcrmtBbs(@Param("bandRcrmtPostNo") Long bandRcrmtPostNo);
    void deleteComtnBbsByPostNo(@Param("postNo") Long postNo);

    // ============================================================
    // 권한 체크
    // ============================================================
    
    boolean checkBandMasterPermission(@Param("bandId") Long bandId, @Param("mbrId") Long mbrId);

    // ============================================================
    // ✅ 밴드 가입 신청
    // ============================================================
    
    /**
     * ✅ 중복 신청 체크
     * @param bandRcrmtPostNo 모집글 번호
     * @param mbrId 회원 ID
     * @return 중복 여부 (true: 중복, false: 중복 아님)
     */
    boolean checkDuplicateApply(
        @Param("bandRcrmtPostNo") Long bandRcrmtPostNo, 
        @Param("mbrId") Long mbrId
    );
    
    void insertBandJoinApply(BandJoinAply bandJoinAply);
    
    List<BandJoinAply> selectMyApplications(
        @Param("mbrId") Long mbrId, 
        @Param("status") String status
    );
    
    BandJoinAply selectBandJoinApplyById(@Param("bandJoinAplySn") Long bandJoinAplySn);
    
    void updateBandJoinApply(BandJoinAply bandJoinAply);
    
    void cancelBandJoinApply(@Param("bandJoinAplySn") Long bandJoinAplySn);
}