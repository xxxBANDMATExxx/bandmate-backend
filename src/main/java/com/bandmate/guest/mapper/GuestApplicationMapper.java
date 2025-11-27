package com.bandmate.guest.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.bandmate.guest.dto.GuestApplicationResponseDTO;
import com.bandmate.guest.dto.GuestResponseDTO;
import com.bandmate.guest.entity.GuestAply;
import com.bandmate.guest.entity.RcrmtPositionGuest;

@Mapper
public interface GuestApplicationMapper {
    
	// 지원서 등록 및 작성
    int applyGuest(GuestAply guestAply);
    
    int writeApplicationPosition(RcrmtPositionGuest position);
    
    // 지원 현황 조회
    List<GuestApplicationResponseDTO> getApplicationsByGuestPostNo(
        @Param("guestRecruitmentPostNo") Long guestRecruitmentPostNo
    );
    
    List<GuestApplicationResponseDTO> getMyApplications(
        @Param("mbrId") Long mbrId
    );
    
    // 특정 게시글에 대한 내 신청 조회
    GuestApplicationResponseDTO getMyApplicationByPostNo(
        @Param("guestRecruitmentPostNo") Long guestRecruitmentPostNo,
        @Param("mbrId") Long mbrId
    );
    
    GuestAply getApplicationById(
        @Param("guestAplyId") Long guestAplyId
    );
    
    // 지원서 관리 및 삭제 ( UPDATE / DELETE )
    int isApplicationStatus(
        @Param("guestAplyId") Long guestAplyId,
        @Param("joinSttsCd") String joinSttsCd
    );
    
    int deleteApplication(
        @Param("guestAplyId") Long guestAplyId
    );
    
    int deleteApplicationPositions(
        @Param("guestAplyId") Long guestAplyId
    );
    
    List<GuestResponseDTO> getMyRecruitmentPosts(@Param("mbrId") Long mbrId);
}