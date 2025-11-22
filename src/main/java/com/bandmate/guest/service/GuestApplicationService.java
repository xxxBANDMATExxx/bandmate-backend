package com.bandmate.guest.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bandmate.exception.CustomException;
import com.bandmate.exception.ErrorCode;
import com.bandmate.guest.dto.GuestApplicationRequestDTO;
import com.bandmate.guest.dto.GuestApplicationResponseDTO;
import com.bandmate.guest.entity.GuestAply;
import com.bandmate.guest.entity.RcrmtPositionGuest;
import com.bandmate.guest.mapper.GuestApplicationMapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Transactional
@Slf4j
@RequiredArgsConstructor
@Service("guestApplicationService") 
public class GuestApplicationService { 

    // 신청 상태 코드 상수 정의
    private static final String STATUS_PENDING = "pending";
    private static final String STATUS_ACCEPTED = "accepted";
    private static final String STATUS_REJECTED = "rejected";

    private final GuestApplicationMapper applicationMapper;

    /**
     * @apply 게스트 신청
     */
    public GuestApplicationResponseDTO applyForGuest(
             GuestApplicationRequestDTO requestDTO, Long memberId) {
        
        // 1. 신청 저장 (@applyGuest)
        GuestAply guestAply = new GuestAply();
        guestAply.setGuestRecruitmentPostNo(requestDTO.getGuestRecruitmentPostNo());
        guestAply.setMbrId(memberId);
        guestAply.setGuestAplyCn(requestDTO.getApplicationContent());
        guestAply.setJoinSttsCd(STATUS_PENDING); 
        
        applicationMapper.applyGuest(guestAply); 
        Long guestAplyId = guestAply.getGuestAplyId();
        
        if (guestAplyId == null) {
             throw new CustomException(ErrorCode.DATABASE_ERROR);
        }
        
        // 2. 신청 포지션 저장 (@writeApplicationPosition)
        requestDTO.getAppliedPositions().forEach(positionCd -> {
            RcrmtPositionGuest position = new RcrmtPositionGuest();
            position.setPositionCd(positionCd);
            position.setGuestAplyId(guestAplyId);
            position.setRcrmtNope(1); // 1인 신청으로 가정

            applicationMapper.writeApplicationPosition(position); 
        });
        
        // 3. 신청 정보 조회 후 반환
       // GuestAply application = applicationMapper.getApplicationById(guestAplyId);
        
        // TODO: Entity -> ResponseDTO 변환 로직 필요
        return null; 
    }

    /**
     * @get 게스트 신청 목록 조회 (모집글 작성자용)
     */
    public List<GuestApplicationResponseDTO> getApplicationsByGuestPostNo(Long guestRecruitmentPostNo) {
        return applicationMapper.getApplicationsByGuestPostNo(guestRecruitmentPostNo);
    }

    /**
     * @get 내 게스트 신청 내역 조회
     */
    public List<GuestApplicationResponseDTO> getMyApplications(Long memberId) {
        return applicationMapper.getMyApplications(memberId);
    }

    /**
     * @is 게스트 신청 승인
     */
    public void acceptApplication(Long guestAplyId, Long memberId) {
        // TODO: 해당 모집글 작성자인지 권한 확인 로직 필요
        applicationMapper.isApplicationStatus(guestAplyId, STATUS_ACCEPTED);
        
        // TODO: GUESTLINEUP에 추가 필요 시 구현
    }

    /**
     * @is 게스트 신청 거절
     */
    public void rejectApplication(Long guestAplyId, Long memberId) {
        // TODO: 해당 모집글 작성자인지 권한 확인 로직 필요
        applicationMapper.isApplicationStatus(guestAplyId, STATUS_REJECTED);
    }

    /**
     * @cancel 게스트 신청 취소 (신청자가 직접)
     */
    public void cancelApplication(Long guestAplyId, Long memberId) {
        
        GuestAply application = applicationMapper.getApplicationById(guestAplyId);
        
        if (application == null) {
            throw new CustomException(ErrorCode.NOT_FOUND);
        }
        
        if (!application.getMbrId().equals(memberId)) {
            throw new CustomException(ErrorCode.FORBIDDEN);
        }
        
        if (!STATUS_PENDING.equals(application.getJoinSttsCd())) { 
            throw new CustomException(ErrorCode.INVALID_TYPE_VALUE);
        }
        
        applicationMapper.deleteApplicationPositions(guestAplyId);
        applicationMapper.deleteApplication(guestAplyId);
    }
}