package com.bandmate.band.mapper;

import com.bandmate.band.entity.BandRecruitment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface BandRecruitmentMapper {
	
	

    // ========== INSERT ==========

    /**
     * 밴드 모집글 등록
     */
    void insertBandRecruitment(BandRecruitment bandRecruitment);

    /**
     * 포지션 등록
     */
    void insertPosition(@Param("bandRcrmtPostNo") Long bandRcrmtPostNo,
                       @Param("positionCd") String positionCd);

    // ========== SELECT ==========

    /**
     * 밴드 마스터 권한 확인
     */
    boolean isBandMaster(@Param("memberId") Long memberId,
                        @Param("bandId") Long bandId);

    /**
     * 밴드 모집글 목록 조회
     */
    List<BandRecruitment> selectBandRecruitmentList(
            @Param("positionCd") String positionCd,
            @Param("regionCd") String regionCd,
            @Param("startAge") String startAge,
            @Param("endAge") String endAge);

    /**
     * 밴드 모집글 상세 조회
     */
    BandRecruitment selectBandRecruitmentById(@Param("bandRcrmtPostNo") Long bandRcrmtPostNo);

    /**
     * 포지션 목록 조회
     */
    List<String> selectPositions(@Param("bandRcrmtPostNo") Long bandRcrmtPostNo);

    // ========== UPDATE ==========

    /**
     * 밴드 모집글 수정
     */
    void updateBandRecruitment(BandRecruitment bandRecruitment);

    // ========== DELETE ==========

    /**
     * 포지션 삭제
     */
    void deletePositions(@Param("bandRcrmtPostNo") Long bandRcrmtPostNo);

    /**
     * 밴드 모집글 삭제
     */
    void deleteBandRecruitment(@Param("bandRcrmtPostNo") Long bandRcrmtPostNo);
}