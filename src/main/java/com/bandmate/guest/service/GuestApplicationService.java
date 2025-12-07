package com.bandmate.guest.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bandmate.exception.CustomException;
import com.bandmate.exception.ErrorCode;
import com.bandmate.guest.dto.GuestApplicationRequestDTO;
import com.bandmate.guest.dto.GuestApplicationResponseDTO;
import com.bandmate.guest.dto.GuestResponseDTO;
import com.bandmate.guest.entity.GuestAply;
import com.bandmate.guest.entity.GuestRcrmtBbs;
import com.bandmate.guest.entity.RcrmtPositionGuest;
import com.bandmate.guest.mapper.GuestApplicationMapper;
import com.bandmate.guest.mapper.GuestMapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Transactional
@Slf4j
@RequiredArgsConstructor
@Service("guestApplicationService") 
public class GuestApplicationService { 

    private static final String STATUS_PENDING = "join_stts_cd_01";
    private static final String STATUS_ACCEPTED = "join_stts_cd_04";
    private static final String STATUS_REJECTED = "join_stts_cd_03";

    private final GuestApplicationMapper applicationMapper;
    private final GuestMapper guestMapper;

    // 신청하기
    public GuestApplicationResponseDTO applyForGuest(GuestApplicationRequestDTO requestDTO, Long memberId) {
        
        // 1. 신청 기본 정보 저장
        GuestAply guestAply = new GuestAply();
        guestAply.setGuestRecruitmentPostNo(requestDTO.getGuestRecruitmentPostNo());
        guestAply.setMbrId(memberId);
        guestAply.setGuestAplyCn(requestDTO.getApplicationContent());
        guestAply.setJoinSttsCd(STATUS_PENDING); 
        
        applicationMapper.applyGuest(guestAply); 
        
        if (guestAply.getGuestAplyId() == null) {
             throw new CustomException(ErrorCode.DATABASE_ERROR);
        }
        
        // 2. 신청 포지션 저장
        if(requestDTO.getAppliedPositions() != null) {
            requestDTO.getAppliedPositions().forEach(positionCd -> {
                RcrmtPositionGuest position = new RcrmtPositionGuest();
                position.setPositionCd(positionCd);
                position.setGuestAplyId(guestAply.getGuestAplyId());
                position.setRcrmtNope(1); 
                applicationMapper.writeApplicationPosition(position); 
            });
        }
        
        // 3. 저장된 정보 조회하여 반환 (Mapper에 해당 메서드가 없다면 구현 필요, 여기선 임시로 null 대신 객체 생성)
        // 실제로는 applicationMapper.getApplicationById(guestAplyId) 등으로 조회해서 DTO 변환해야 함
        return new GuestApplicationResponseDTO(); 
    }

    // 목록 조회
    @Transactional(readOnly = true)
    public List<GuestApplicationResponseDTO> getApplicationsByGuestPostNo(Long guestRecruitmentPostNo,Long memberId) {
    	// 2. [검증 단계] 게시글 정보 가져오기
    	GuestRcrmtBbs post = guestMapper.getGuestPostById(guestRecruitmentPostNo);

        if (post == null) {
             throw new CustomException(ErrorCode.POST_NOT_FOUND);
        }

        // 3. [핵심] 로그인한 사람(memberId)과 글 작성자(post.getWriterId)가 같은지 비교
        if (!post.getMbrId().equals(memberId)) {
            throw new CustomException(ErrorCode.FORBIDDEN); 
        }

        // 4. 검증 통과 시 목록 반환
        return applicationMapper.getApplicationsByGuestPostNo(guestRecruitmentPostNo);
    }

    @Transactional(readOnly = true)
    public List<GuestApplicationResponseDTO> getMyApplications(Long memberId) {
        return applicationMapper.getMyApplications(memberId);
    }

    // 승인
    public void acceptApplication(Long guestAplyId, Long memberId) {
        // TODO: 권한 체크 로직 추가 권장 (memberId가 해당 모집글 작성자인지)
        applicationMapper.isApplicationStatus(guestAplyId, STATUS_ACCEPTED);
    }

    // 거절
    public void rejectApplication(Long guestAplyId, Long memberId) {
        applicationMapper.isApplicationStatus(guestAplyId, STATUS_REJECTED);
    }

    // 취소
    public void cancelApplication(Long guestAplyId, Long memberId) {
        GuestAply application = applicationMapper.getApplicationById(guestAplyId);
        
        if (application == null) throw new CustomException(ErrorCode.NOT_FOUND);
        if (!application.getMbrId().equals(memberId)) throw new CustomException(ErrorCode.FORBIDDEN);
        if (!STATUS_PENDING.equals(application.getJoinSttsCd())) throw new CustomException(ErrorCode.INVALID_TYPE_VALUE);
        
        applicationMapper.deleteApplicationPositions(guestAplyId);
        applicationMapper.deleteApplication(guestAplyId);
    }
    
    /**
     * 특정 게시글에 대한 내 신청 상태 조회
     */
    @Transactional(readOnly = true)
    public GuestApplicationResponseDTO getMyApplicationByPostNo(
        Long guestRecruitmentPostNo, 
        Long memberId
    ) {
        return applicationMapper.getMyApplicationByPostNo(
            guestRecruitmentPostNo, 
            memberId
        );
    }
    
    // [추가] 내가 쓴 모집글 목록 조회
    @Transactional(readOnly = true)
    public List<GuestResponseDTO> getMyRecruitmentPosts(Long memberId) {
        return applicationMapper.getMyRecruitmentPosts(memberId);
    }
    
}