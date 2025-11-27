package com.bandmate.band.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.bandmate.band.dto.BandScheduleDTO;
import com.bandmate.band.entity.Band;
import com.bandmate.band.entity.BandGallery;
import com.bandmate.band.entity.BandGenre;
import com.bandmate.band.entity.BandJoinAply;
import com.bandmate.band.entity.BandMember;
import com.bandmate.band.entity.BandRcrmtBbs;
import com.bandmate.band.entity.BandSchedule;
import com.bandmate.band.entity.RcrmtPosition;

/**
 * 밴드 매퍼 인터페이스
 */
@Mapper
public interface BandMapper {

    // ============================================
    // 밴드 생성 관련
    // ============================================
    
    /**
     * 밴드 등록
     */
    void insertBand(Band band);
    
    /**
     * 밴드 프로필 이미지 업데이트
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
     * 내가 마스터인 밴드 목록 조회
     */
    List<BandRcrmtBbs> getMyMasterBands(@Param("mbrId") Long mbrId);
    
    /**
     * 내가 속한 모든 밴드 조회 (마스터 + 일반 멤버)
     */
    List<Band> getMyBands(@Param("mbrId") Long mbrId);
    
    // 밴드 기본 정보 수정
    void updateBand(Band band);

    // 밴드 이미지 파일 인덱스 조회
    String getBandImageFileIdx(@Param("bandId") Long bandId);

    // ============================================
    // 밴드 모집글 관련
    // ============================================
    
    /**
     * 공통 게시판 등록
     */
    void insertComtnBbs(BandRcrmtBbs bandRcrmtBbs);
    
    /**
     * 밴드 모집글 등록
     */
    void insertBandRcrmtBbs(BandRcrmtBbs bandRcrmtBbs);
    
    /**
     * 모집 포지션 등록
     */
    void insertRcrmtPosition(RcrmtPosition rcrmtPosition);
    
    /**
     * 밴드 모집글 목록 조회
     */
    List<BandRcrmtBbs> getBandRecruitList(
        @Param("genreCd") String genreCd,
        @Param("regionCd") String regionCd,
        @Param("positionCd") String positionCd
    );
    
    /**
     * 밴드 모집글 상세 조회
     */
    BandRcrmtBbs getBandRecruitById(@Param("bandRcrmtPostNo") Long bandRcrmtPostNo);
    
    /**
     * 대기 중인 신청 체크 (join_stts_cd_01만)
     */
    boolean checkPendingApply(@Param("bandRcrmtPostNo") Long bandRcrmtPostNo, @Param("mbrId") Long mbrId);
    /**
     * 밴드 가입 유무 조회
     */
    boolean checkIfAlreadyMember(@Param("bandRcrmtPostNo") Long bandRcrmtPostNo, @Param("mbrId") Long mbrId);
    
    /**
     * 모집글의 포지션 목록 조회
     */
    List<String> getPositionsByRecruitId(@Param("bandRcrmtPostNo") Long bandRcrmtPostNo);
    
    /**
     * 공통 게시판 수정
     */
    void updateComtnBbs(BandRcrmtBbs bandRcrmtBbs);
    
    /**
     * 밴드 모집글 수정
     */
    void updateBandRcrmtBbs(BandRcrmtBbs bandRcrmtBbs);
    
    /**
     * 모집 포지션 삭제
     */
    void deleteRcrmtPositions(@Param("bandRcrmtPostNo") Long bandRcrmtPostNo);
    
    /**
     * 모집 포지션 삭제 (POST_NO 기준)
     */
    void deleteRcrmtPositionsByPostNo(@Param("bandRcrmtPostNo") Long bandRcrmtPostNo);
    
//    /**
//     * 밴드 모집글 삭제
//     */
//    void deleteBandRcrmtBbs(@Param("bandRcrmtPostNo") Long bandRcrmtPostNo);
//   
    /**
     * 밴드 모집글 비활성화 (기존: 삭제)
     */
    void deactivateBandRcrmtBbs(@Param("bandRcrmtPostNo") Long bandRcrmtPostNo);
    
    /**
     * 공통 게시판 삭제
     */
    void deleteComtnBbsByPostNo(@Param("postNo") Long postNo);
    
    /**
     * 밴드마스터 권한 확인
     */
    boolean checkBandMasterPermission(@Param("bandId") Long bandId, @Param("mbrId") Long mbrId);

    // ============================================
    // 밴드 가입 신청 관련
    // ============================================
    
    /**
     * 밴드 가입 신청 등록
     */
    void insertBandJoinApply(BandJoinAply bandJoinAply);
    
    /**
     * 중복 신청 체크
     */
    boolean checkDuplicateApply(
        @Param("bandRcrmtPostNo") Long bandRcrmtPostNo,
        @Param("mbrId") Long mbrId
    );
    
    /**
     * 내 신청 내역 조회
     */
    List<BandJoinAply> getMyApplications(
        @Param("mbrId") Long mbrId,
        @Param("status") String status
    );
    
    /**
     * 신청 정보 단건 조회
     */
    BandJoinAply getBandJoinApplyById(@Param("bandJoinAplySn") Long bandJoinAplySn);
    
    /**
     * 신청 수정
     */
    void updateBandJoinApply(BandJoinAply bandJoinAply);
    
    /**
     * 신청 취소
     */
    void cancelBandJoinApply(@Param("bandJoinAplySn") Long bandJoinAplySn);

    // ============================================
    // ✅ 신규: 밴드마스터 관리 기능
    // ============================================
    
    /**
     * 특정 모집글의 신청자 목록 조회
     */
    List<BandJoinAply> getApplicationsByRecruitPost(@Param("bandRcrmtPostNo") Long bandRcrmtPostNo);
    
    /**
     * 신청 승인
     */
    void approveBandJoinApply(@Param("bandJoinAplySn") Long bandJoinAplySn);
    
    /**
     * 신청 거절
     */
    void rejectBandJoinApply(@Param("bandJoinAplySn") Long bandJoinAplySn);
    
    /**
     * 모집 완료 처리
     */
    void completeBandRecruit(@Param("bandRcrmtPostNo") Long bandRcrmtPostNo);
    
    /**
     * 마스터 위임
     */
    void delegateMaster(
        @Param("bandId") Long bandId,
        @Param("currentMasterId") Long currentMasterId,
        @Param("newMasterId") Long newMasterId
    );
    
    // ============================================
    // ✅ 신규: 밴드 메인 페이지 관련
    // ============================================
    
    /**
     * 밴드 상세 조회
     */
    Band getBandDetail(
        @Param("bandId") Long bandId, 
        @Param("mbrId") Long mbrId
    );
    
    /**
     * 밴드 멤버 목록 조회 (마스터 제외)
     */
    List<BandMember> getBandMembers(@Param("bandId") Long bandId);
    
    /**
     * 활성 모집글 번호 조회
     */
    Long getActiveRecruitPostId(@Param("bandId") Long bandId);
    
    /**
     * 밴드 삭제
     */
    void deleteBand(@Param("bandId") Long bandId);
    
    /**
     * 밴드 멤버 삭제
     */
    void deleteBandMembers(@Param("bandId") Long bandId);
    
    /**
     * 밴드 장르 삭제
     */
    void deleteBandGenres(@Param("bandId") Long bandId);
    
    /**
     * 밴드 장르 코드 목록 조회
     */
    List<String> getBandGenreCodes(@Param("bandId") Long bandId);
    
    /**
     * 밴드 평균 연령 조회
     */
    Integer getBandAverageAge(@Param("bandId") Long bandId);
    
    /**
     * 밴드 일정 목록 조회
     * @param bandId 밴드 ID
     * @return 일정 목록
     */
    List<BandSchedule> getBandSchedules(@Param("bandId") Long bandId);

    /**
     * 밴드 일정 추가
     */
    void insertBandSchedule(BandScheduleDTO scheduleDTO);

    /**
     * 밴드 일정 단건 조회
     */
    BandScheduleDTO getBandScheduleById(Long scheduleId);

    /**
     * 밴드 일정 수정
     */
    void updateBandSchedule(BandScheduleDTO scheduleDTO);

    /**
     * 밴드 일정 삭제
     */
    void deleteBandSchedule(Long scheduleId);
    /**
     * 밴드 멤버 확인 (bandId 기반)
     */
    boolean checkBandMember(@Param("bandId") Long bandId, @Param("mbrId") Long mbrId);
    /**
	⭐ 특정 멤버 삭제 (탈퇴용)
	*/
    void deleteBandMemberByMbrId(@Param("bandId") Long bandId, @Param("mbrId") Long mbrId);
    
    /**
	⭐ 밴드 갤러리 추가
	*/
    void insertBandGallery(BandGallery bandGallery);
    
    /**
	⭐ 밴드 갤러리 추가
     */
    List<BandGallery> getBandGalleryInfoByBandId(Long bandId);
    
    /**
     * BandGallery 단건 조회
     */
    BandGallery selectBandGalleryById(@Param("bandGallerySn") Long bandGallerySn);

    /**
     * BandGallery 삭제
     */
    int deleteBandGallery(@Param("bandGallerySn") Long bandGallerySn);

	
	// ============================================
	// 조회수 관련
	// ============================================

	int createViewsBandHistory(@Param("bandRcrmtPostNo") Long bandRcrmtPostNo,@Param("mbrId") Long mbrId);

	void increaseInqCnt(Long postNo);

	int checkViewLog(@Param("postNo") Long postNo, @Param("mbrId") Long mbrId);
	
	/**
	 * 조회 기록 등록 (중복 시 무시)
	 * @return 영향받은 행 수 (0: 중복/이미 조회, 1: 신규 등록)
	 */
	int insertReadLog(@Param("postNo") Long postNo, @Param("mbrId") Long mbrId);

	/**
	 * 조회수 증가
	 */
	void increaseViewCount(@Param("postNo") Long postNo);
}