package com.bandmate.band.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import com.bandmate.band.dto.BandJoinApplyRequestDTO;
import com.bandmate.band.dto.BandJoinApplyResponseDTO;

@Mapper
public interface BandJoinApplyMapper {

    // 1️⃣ 가입신청 추가
    void insertJoinApply(BandJoinApplyRequestDTO dto);

    // 2️⃣ 모집글별 신청 조회
    List<BandJoinApplyResponseDTO> selectByRecruitmentPostNo(Long bandRcrmtPostNo);

    // 3️⃣ 특정 가입신청 삭제
    void deleteById(Long bandJoinAplyId);

    // 4️⃣ 신청 상태 업데이트
    void updateJoinStts(BandJoinApplyRequestDTO dto);
    
}
