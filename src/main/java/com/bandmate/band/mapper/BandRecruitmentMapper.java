package com.bandmate.band.mapper;

import com.bandmate.band.entity.BandRecruitment;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

@Mapper
public interface BandRecruitmentMapper {

    // 모집글 등록
    void insertBandRecruitment(BandRecruitment bandRecruitment);

    // 모집글 전체 조회
    List<BandRecruitment> selectAll();

    // 모집글 상세 조회
    BandRecruitment selectById(Long bandRcrmtPostNo);

    // 모집글 수정
    void updateBandRecruitment(BandRecruitment bandRecruitment);

    // 모집글 삭제
    void deleteBandRecruitment(Long bandRcrmtPostNo);
}
