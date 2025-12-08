package com.bandmate.guest.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.bandmate.guest.dto.GuestRequestDTO;
import com.bandmate.guest.dto.GuestResponseDTO;
import com.bandmate.guest.dto.PositionInfoDTO;
import com.bandmate.guest.entity.GuestRcrmtBbs;
import com.bandmate.guest.entity.GuestRcrmtPosition; 

@Mapper
public interface GuestMapper {
    
	List<GuestResponseDTO> selectMyGuestPosts(Long memberId);
	
    // 모집글 등록 (write)
    int writeComtnBbs(GuestRequestDTO dto);
    
    int writeGuestRcrmtBbs(GuestRequestDTO dto);
    
    // 모집 포지션 등록 (write)
    int writeRcrmtPosition(GuestRcrmtPosition position);
    
    // 모집글 조회 (get)
    List<GuestResponseDTO> getGuestPostList(
        @Param("region") String region,
        @Param("startAge") String startAge,
        @Param("endAge") String endAge,
        @Param("gender") String gender,
        @Param("position") String position
    );
    
    GuestRcrmtBbs getGuestPostById(@Param("guestRecruitmentPostNo") Long guestRecruitmentPostNo);
    List<PositionInfoDTO> getPositionsByGuestPostNo(@Param("guestRecruitmentPostNo") Long guestRecruitmentPostNo);
    
    // 모집글 수정 (edit)
    int editComtnBbs(GuestRcrmtBbs guestRcrmtBbs);
    int editGuestRcrmtBbs(GuestRcrmtBbs guestRcrmtBbs);
    
    // 모집글 삭제 (delete)
    int deleteRcrmtPositionGuestByGuestPostNo(Long guestRecruitmentPostNo);
    int deletePositionsByGuestPostNo(@Param("guestRecruitmentPostNo") Long guestRecruitmentPostNo);
    int deleteGuestAplyByGuestPostNo(Long guestRecruitmentPostNo);
    int deleteGuestRcrmtBbs(@Param("guestRecruitmentPostNo") Long guestRecruitmentPostNo);
    int deleteComtnBbs(@Param("postNo") Long postNo);
    int completeGuestRecruitment(@Param("guestRecruitmentPostNo") Long guestRecruitmentPostNo);
}