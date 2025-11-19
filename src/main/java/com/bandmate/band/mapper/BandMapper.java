package com.bandmate.band.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.bandmate.band.entity.Band;
import com.bandmate.band.entity.BandGenre;
import com.bandmate.band.entity.BandMember;
import com.bandmate.band.entity.BandRcrmtBbs;
import com.bandmate.band.entity.RcrmtPosition;

import java.util.List;

/**
 * 밴드 매퍼 인터페이스
 * 모든 SQL은 BandMapper.xml에 정의
 */
@Mapper
public interface BandMapper {

    // ============================================
    // 기존 밴드 생성 관련
    // ============================================
    
    /**
     * 밴드 생성
     */
    void insertBand(Band band);

    /**
     * 밴드 대표 이미지 업데이트
     */
    void updateBandProfileImage(@Param("bandId") Long bandId, @Param("rprsFileIdx") String rprsFileIdx);

    /**
     * 밴드 멤버 등록
     */
    void insertBandMember(BandMember bandMember);

    /**
     * 밴드 장르 등록
     */
    void insertBandGenre(BandGenre bandGenre);

    // ============================================
    // 내 밴드 목록 조회
    // ============================================
    
    /**
     * 내가 밴드마스터로 있는 밴드 목록 조회
     */
    List<BandRcrmtBbs> selectMyMasterBands(@Param("mbrId") Long mbrId);

    // ============================================
    // 밴드 모집글 작성
    // ============================================
    
    /**
     * COMTNBBS 테이블에 게시글 등록
     */
    void insertComtnBbs(BandRcrmtBbs bandRcrmtBbs);

    /**
     * BANDRCRMTBBS 테이블에 모집글 등록
     */
    void insertBandRcrmtBbs(BandRcrmtBbs bandRcrmtBbs);

    /**
     * RCRMTPOSITIONBAND 테이블에 포지션 등록
     */
    void insertRcrmtPosition(RcrmtPosition rcrmtPosition);

    // ============================================
    // 밴드 모집글 조회
    // ============================================
    
    /**
     * 모집글 목록 조회
     */
    List<BandRcrmtBbs> selectBandRecruitList(
        @Param("genreCd") String genreCd,
        @Param("regionCd") String regionCd,
        @Param("positionCd") String positionCd
    );

    /**
     * 모집글 상세 조회
     */
    BandRcrmtBbs selectBandRecruitById(@Param("bandRcrmtPostNo") Long bandRcrmtPostNo);

    /**
     * 모집 포지션 조회
     */
    List<String> selectPositionsByRecruitId(@Param("bandRcrmtPostNo") Long bandRcrmtPostNo);

    // ============================================
    // 밴드 모집글 수정
    // ============================================
    
    /**
     * COMTNBBS 테이블 수정
     */
    void updateComtnBbs(BandRcrmtBbs bandRcrmtBbs);

    /**
     * BANDRCRMTBBS 테이블 수정
     */
    void updateBandRcrmtBbs(BandRcrmtBbs bandRcrmtBbs);

    /**
     * 기존 포지션 삭제
     */
    void deleteRcrmtPositions(@Param("bandRcrmtPostNo") Long bandRcrmtPostNo);

    // ============================================
    // 밴드 모집글 삭제
    // ============================================
    
    /**
     * RCRMTPOSITIONBAND 삭제
     */
    void deleteRcrmtPositionsByPostNo(@Param("bandRcrmtPostNo") Long bandRcrmtPostNo);

    /**
     * BANDRCRMTBBS 삭제
     */
    void deleteBandRcrmtBbs(@Param("bandRcrmtPostNo") Long bandRcrmtPostNo);

    /**
     * COMTNBBS 삭제
     */
    void deleteComtnBbsByPostNo(@Param("postNo") Long postNo);

    // ============================================
    // 권한 체크
    // ============================================
    
    /**
     * 밴드 마스터 권한 확인
     */
    boolean checkBandMasterPermission(
        @Param("bandId") Long bandId,
        @Param("mbrId") Long mbrId
    );
}