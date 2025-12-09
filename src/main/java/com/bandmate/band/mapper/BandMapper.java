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
 * 밴드 매퍼 인터페이스 (MyBatis)
 */
@Mapper
public interface BandMapper {

    // ============================================
    // 밴드 생성 및 기본 정보 관련
    // ============================================

    /**
     * 밴드 등록 (ID 자동 생성)
     * @param band 밴드 Entity
     */
    void insertBand(Band band);

    /**
     * 밴드 대표 이미지 파일 ID 업데이트
     * @param bandId 밴드 ID
     * @param rprsFileIdx 대표 파일 인덱스
     */
    void updateBandProfileImage(@Param("bandId") Long bandId, @Param("rprsFileIdx") String rprsFileIdx);

    /**
     * 밴드 멤버 등록 (밴드 마스터 포함)
     * @param bandMember 밴드 멤버 Entity
     */
    void insertBandMember(BandMember bandMember);

    /**
     * 밴드 장르 등록
     * @param bandGenre 밴드 장르 Entity
     */
    void insertBandGenre(BandGenre bandGenre);

    // ============================================
    // 밴드 정보 수정 및 조회
    // ============================================

    /**
     * 내가 마스터인 밴드 목록 조회
     * @param mbrId 회원 ID
     * @return 밴드 모집 게시글 목록 (밴드 정보 포함)
     */
    List<BandRcrmtBbs> getMyMasterBands(@Param("mbrId") Long mbrId);

    /**
     * 내가 속한 모든 밴드 조회 (마스터 + 일반 멤버)
     * @param mbrId 회원 ID
     * @return 밴드 목록
     */
    List<Band> getMyBands(@Param("mbrId") Long mbrId);

    /**
     * 밴드 기본 정보 수정
     * @param band 수정할 밴드 Entity
     */
    void updateBand(Band band);

    /**
     * 현재 밴드 프로필 이미지의 파일 인덱스 조회
     * @param bandId 밴드 ID
     * @return 파일 인덱스 (rprsFileIdx)
     */
    String getBandImageFileIdx(@Param("bandId") Long bandId);

    // 밴드 장르 삭제
    void deleteBandGenres(@Param("bandId") Long bandId);


    // ============================================
    // 밴드 모집글 관련 (BandRcrmtBbs)
    // ============================================

    /**
     * 공통 게시판 등록 (상위 테이블)
     * @param bandRcrmtBbs 게시글 Entity
     */
    void insertComtnBbs(BandRcrmtBbs bandRcrmtBbs);

    /**
     * 밴드 모집글 등록 (하위 테이블)
     * @param bandRcrmtBbs 모집글 Entity
     */
    void insertBandRcrmtBbs(BandRcrmtBbs bandRcrmtBbs);

    /**
     * 모집 포지션 등록
     * @param rcrmtPosition 모집 포지션 Entity
     */
    void insertRcrmtPosition(RcrmtPosition rcrmtPosition);

    /**
     * 밴드 모집글 목록 조회 (필터링 조건 적용)
     * @param genreCd 장르 코드
     * @param regionCd 지역 코드
     * @param positionCd 포지션 코드
     * @return 모집글 목록
     */
    List<BandRcrmtBbs> getBandRecruitList(
        @Param("genreCd") String genreCd,
        @Param("regionCd") String regionCd,
        @Param("positionCd") String positionCd
    );

    /**
     * 밴드 모집글 상세 조회
     * @param bandRcrmtPostNo 밴드 모집글 번호
     * @return 모집글 Entity
     */
    BandRcrmtBbs getBandRecruitById(@Param("bandRcrmtPostNo") Long bandRcrmtPostNo);

    /**
     * 모집글의 포지션 목록 조회
     * @param bandRcrmtPostNo 밴드 모집글 번호
     * @return 포지션 코드 목록
     */
    List<String> getPositionsByRecruitId(@Param("bandRcrmtPostNo") Long bandRcrmtPostNo);

    /**
     * 공통 게시판 수정 (제목, 내용 등)
     * @param bandRcrmtBbs 게시글 Entity
     */
    void updateComtnBbs(BandRcrmtBbs bandRcrmtBbs);

    /**
     * 밴드 모집글 수정 (나이, 성별, 지역 등)
     * @param bandRcrmtBbs 모집글 Entity
     */
    void updateBandRcrmtBbs(BandRcrmtBbs bandRcrmtBbs);

    /**
     * 모집 포지션 삭제 (모집글 번호 기준)
     * @param bandRcrmtPostNo 밴드 모집글 번호
     */
    void deleteRcrmtPositions(@Param("bandRcrmtPostNo") Long bandRcrmtPostNo);

    /**
     * 모집 포지션 삭제 (POST_NO 기준, `deleteRcrmtPositions`와 기능 중복 가능성)
     * @param bandRcrmtPostNo 밴드 모집글 번호
     */
    void deleteRcrmtPositionsByPostNo(@Param("bandRcrmtPostNo") Long bandRcrmtPostNo);

    /**
     * 밴드 모집글 비활성화 (논리적 삭제, USE_YN = 'N' 등)
     * @param bandRcrmtPostNo 밴드 모집글 번호
     */
    void deactivateBandRcrmtBbs(@Param("bandRcrmtPostNo") Long bandRcrmtPostNo);

    /**
     * 공통 게시판 삭제
     * @param postNo 공통 게시판 번호
     */
    void deleteComtnBbsByPostNo(@Param("postNo") Long postNo);

    // ============================================
    // 밴드 가입 신청 관련
    // ============================================

    /**
     * 대기 중인 신청 체크 (상태 코드 `join_stts_cd_01`만)
     * @param bandRcrmtPostNo 밴드 모집글 번호
     * @param mbrId 회원 ID
     * @return 대기 중인 신청이 있으면 true
     */
    boolean checkPendingApply(@Param("bandRcrmtPostNo") Long bandRcrmtPostNo, @Param("mbrId") Long mbrId);

    /**
     * 밴드 가입 유무 조회 (이미 밴드 멤버인지 확인)
     * @param bandRcrmtPostNo 밴드 모집글 번호 (밴드 ID를 찾기 위함)
     * @param mbrId 회원 ID
     * @return 이미 멤버이면 true
     */
    boolean checkIfAlreadyMember(@Param("bandRcrmtPostNo") Long bandRcrmtPostNo, @Param("mbrId") Long mbrId);

    /**
     * 밴드 가입 신청 등록
     * @param bandJoinAply 밴드 가입 신청 Entity
     */
    void insertBandJoinApply(BandJoinAply bandJoinAply);

    /**
     * 내 신청 내역 조회
     * @param mbrId 회원 ID
     * @param status 신청 상태 코드 (예: '01' 신청 대기)
     * @return 밴드 가입 신청 목록
     */
    List<BandJoinAply> getMyApplications(
        @Param("mbrId") Long mbrId,
        @Param("status") String status
    );

    /**
     * 신청 정보 단건 조회
     * @param bandJoinAplySn 밴드 가입 신청 일련번호
     * @return 밴드 가입 신청 Entity
     */
    BandJoinAply getBandJoinApplyById(@Param("bandJoinAplySn") Long bandJoinAplySn);

    /**
     * 신청 수정
     * @param bandJoinAply 수정할 신청 Entity
     */
    void updateBandJoinApply(BandJoinAply bandJoinAply);

    /**
     * 신청 취소 (상태 업데이트)
     * @param bandJoinAplySn 밴드 가입 신청 일련번호
     */
    void cancelBandJoinApply(@Param("bandJoinAplySn") Long bandJoinAplySn);

    // ============================================
    // 밴드마스터 관리 기능
    // ============================================

    /**
     * 밴드마스터 권한 확인
     * @param bandId 밴드 ID
     * @param mbrId 회원 ID
     * @return 마스터 권한이 있으면 true
     */
    boolean checkBandMasterPermission(@Param("bandId") Long bandId, @Param("mbrId") Long mbrId);

    /**
     * 특정 모집글의 신청자 목록 조회
     * @param bandRcrmtPostNo 밴드 모집글 번호
     * @return 신청자 목록
     */
    List<BandJoinAply> getApplicationsByRecruitPost(@Param("bandRcrmtPostNo") Long bandRcrmtPostNo);

    /**
     * 신청 승인 (신청 상태 업데이트)
     * @param bandJoinAplySn 밴드 가입 신청 일련번호
     */
    void approveBandJoinApply(@Param("bandJoinAplySn") Long bandJoinAplySn);

    /**
     * 신청 거절 (신청 상태 업데이트)
     * @param bandJoinAplySn 밴드 가입 신청 일련번호
     */
    void rejectBandJoinApply(@Param("bandJoinAplySn") Long bandJoinAplySn);

    /**
     * 모집 완료 처리 (모집글 상태 업데이트)
     * @param bandRcrmtPostNo 밴드 모집글 번호
     */
    void completeBandRecruit(@Param("bandRcrmtPostNo") Long bandRcrmtPostNo);
    
    /**
     * 특정 모집글에 대한 '신청 중' 상태의 신청 건들을 '거절' 상태로 일괄 변경
     * @param bandRcrmtPostNo 모집글 번호
     * @return 업데이트된 신청 건 수
     */
    int rejectPendingApplicationsByPostNo(Long bandRcrmtPostNo);

    /**
     * 마스터 위임 (기존 마스터 직책 변경 및 새 마스터 직책 부여)
     * @param bandId 밴드 ID
     * @param currentMasterId 현재 마스터 회원 ID
     * @param newMasterId 새 마스터 회원 ID
     */
    void delegateMaster(
        @Param("bandId") Long bandId,
        @Param("currentMasterId") Long currentMasterId,
        @Param("newMasterId") Long newMasterId
    );

    // ============================================
    // 밴드 상세 및 멤버 관리
    // ============================================

    /**
     * 밴드 상세 조회 (마스터/멤버 여부 포함)
     * @param bandId 밴드 ID
     * @param mbrId 로그인 회원 ID (권한 확인용)
     * @return 밴드 Entity
     */
    Band getBandDetail(
        @Param("bandId") Long bandId,
        @Param("mbrId") Long mbrId
    );

    /**
     * 밴드 멤버 목록 조회
     * @param bandId 밴드 ID
     * @return 밴드 멤버 목록
     */
    List<BandMember> getBandMembers(@Param("bandId") Long bandId);

    /**
     * 활성 모집글 번호 조회
     * @param bandId 밴드 ID
     * @return 활성 모집글 번호 (BandRcrmtPostNo)
     */
    Long getActiveRecruitPostId(@Param("bandId") Long bandId);

    /**
     * 밴드 멤버 확인 (bandId 기반)
     * @param bandId 밴드 ID
     * @param mbrId 회원 ID
     * @return 멤버이면 true
     */
    boolean checkBandMember(@Param("bandId") Long bandId, @Param("mbrId") Long mbrId);

    /**
     * 특정 멤버 삭제 (탈퇴/강퇴)
     * @param bandId 밴드 ID
     * @param mbrId 삭제할 회원 ID
     */
    void deleteBandMemberByMbrId(@Param("bandId") Long bandId, @Param("mbrId") Long mbrId);

    /**
     * 밴드 멤버 전체 삭제 (밴드 해체용)
     * @param bandId 밴드 ID
     */
    void deleteBandMembers(@Param("bandId") Long bandId);

    /**
     * 밴드 삭제
     * @param bandId 밴드 ID
     */
    void deleteBand(@Param("bandId") Long bandId);

    // ============================================
    // 밴드 통계 및 갤러리
    // ============================================

    /**
     * 밴드 장르 코드 목록 조회
     * @param bandId 밴드 ID
     * @return 장르 코드 목록
     */
    List<String> getBandGenreCodes(@Param("bandId") Long bandId);

    /**
     * 밴드 평균 연령 조회
     * @param bandId 밴드 ID
     * @return 밴드 평균 연령
     */
    Integer getBandAverageAge(@Param("bandId") Long bandId);

    /**
     * 밴드 갤러리 이미지 정보 추가
     * @param bandGallery 밴드 갤러리 Entity
     */
    void insertBandGallery(BandGallery bandGallery);

    /**
     * 밴드 갤러리 정보 목록 조회
     * @param bandId 밴드 ID
     * @return 밴드 갤러리 목록
     */
    List<BandGallery> getBandGalleryInfoByBandId(Long bandId);

    /**
     * BandGallery 단건 조회
     * @param bandGallerySn 밴드 갤러리 일련번호
     * @return 밴드 갤러리 Entity
     */
    BandGallery selectBandGalleryById(@Param("bandGallerySn") Long bandGallerySn);

    /**
     * BandGallery 삭제
     * @param bandGallerySn 밴드 갤러리 일련번호
     * @return 삭제된 행 수
     */
    int deleteBandGallery(@Param("bandGallerySn") Long bandGallerySn);


    // ============================================
    // 밴드 일정 관련
    // ============================================

    /**
     * 밴드 일정 목록 조회
     * @param bandId 밴드 ID
     * @return 일정 목록
     */
    List<BandSchedule> getBandSchedules(@Param("bandId") Long bandId);

    /**
     * 밴드 일정 추가
     * @param scheduleDTO 밴드 일정 DTO
     */
    void insertBandSchedule(BandScheduleDTO scheduleDTO);

    /**
     * 밴드 일정 단건 조회
     * @param scheduleId 밴드 일정 ID
     * @return 밴드 일정 DTO
     */
    BandScheduleDTO getBandScheduleById(Long scheduleId);

    /**
     * 밴드 일정 수정
     * @param scheduleDTO 밴드 일정 DTO
     */
    void updateBandSchedule(BandScheduleDTO scheduleDTO);

    /**
     * 밴드 일정 삭제
     * @param scheduleId 밴드 일정 ID
     */
    void deleteBandSchedule(Long scheduleId);


    // ============================================
    // 조회수 관련
    // ============================================

    /**
     * 조회수 기록 생성 (사용 여부 확인 필요, 'insertReadLog'와 유사)
     * @param bandRcrmtPostNo 밴드 모집글 번호
     * @param mbrId 회원 ID
     * @return 생성된 행 수
     */
    int createViewsBandHistory(@Param("bandRcrmtPostNo") Long bandRcrmtPostNo,@Param("mbrId") Long mbrId);

    /**
     * 조회수 증가 (사용 여부 확인 필요, 'increaseViewCount'와 유사)
     * @param postNo 공통 게시판 번호
     */
    void increaseInqCnt(Long postNo);

    /**
     * 조회 기록 확인 (사용 여부 확인 필요, 'insertReadLog'에서 대체 가능)
     * @param postNo 공통 게시판 번호
     * @param mbrId 회원 ID
     * @return 조회 기록이 있으면 1, 없으면 0
     */
    int checkViewLog(@Param("postNo") Long postNo, @Param("mbrId") Long mbrId);

    /**
     * 조회 기록 등록 (중복 시 무시, 하루 1회 체크용)
     * @param postNo 공통 게시판 번호
     * @param mbrId 회원 ID
     * @return 영향받은 행 수 (0: 중복/이미 조회, 1: 신규 등록)
     */
    int insertReadLog(@Param("postNo") Long postNo, @Param("mbrId") Long mbrId);

    /**
     * 조회수 증가
     * @param postNo 공통 게시판 번호
     */
    void increaseViewCount(@Param("postNo") Long postNo);
}