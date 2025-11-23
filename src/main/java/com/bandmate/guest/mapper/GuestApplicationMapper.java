package com.bandmate.guest.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.bandmate.guest.dto.GuestApplicationResponseDTO;
import com.bandmate.guest.entity.GuestAply;
import com.bandmate.guest.entity.RcrmtPositionGuest;

@Mapper
public interface GuestApplicationMapper {
    
    /**
     * apply 게스트 신청 등록 (GUESTAPLY)
     */
    int applyGuest(GuestAply guestAply);
    
    /**
     * @write 신청 포지션 등록 (RCRMTPOSITIONGUEST)
     */
    int writeApplicationPosition(RcrmtPositionGuest position);
    
    /**
     * @get 게스트 신청 목록 조회 (모집글 작성자용)
     */
    List<GuestApplicationResponseDTO> getApplicationsByGuestPostNo(
        @Param("guestRecruitmentPostNo") Long guestRecruitmentPostNo
    );
    
    /**
     * @get 내 게스트 신청 내역 조회 (신청자용)
     */
    List<GuestApplicationResponseDTO> getMyApplications(
        @Param("mbrId") Long mbrId
    );
    
    /**
     * @get 게스트 신청 상세 조회
     */
    GuestAply getApplicationById(
        @Param("guestAplyId") Long guestAplyId
    );
    
    /**
     * @is 신청 상태 변경 (승인/거절)
     */
    int isApplicationStatus(
        @Param("guestAplyId") Long guestAplyId,
        @Param("joinSttsCd") String joinSttsCd
    );
    
    /**
     * @delete 신청 삭제
     */
    int deleteApplication(
        @Param("guestAplyId") Long guestAplyId
    );
    
    /**
     * @delete 신청 포지션 삭제
     */
    int deleteApplicationPositions(
        @Param("guestAplyId") Long guestAplyId
    );
}