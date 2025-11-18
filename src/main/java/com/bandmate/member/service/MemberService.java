package com.bandmate.member.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bandmate.member.dto.MemberProfileResponse;
import com.bandmate.member.dto.MemberProfileUpdateRequest;
import com.bandmate.member.entity.Member;
import com.bandmate.member.mapper.MemberMapper;
import com.bandmate.exception.CustomException;
import com.bandmate.exception.ErrorCode;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class MemberService {

    private final MemberMapper memberMapper;
    private final PasswordEncoder passwordEncoder;

    /**
     * 회원 프로필 조회
     */
    public MemberProfileResponse getMemberProfile(String memberEmail) {
        Member member = memberMapper.findByEmail(memberEmail)
            .orElseThrow(() -> new CustomException(ErrorCode.NOT_FOUND));

        return convertToProfileResponse(member);
    }

    /**
     * 닉네임 중복 확인
     */
    public boolean isNicknameAvailable(String memberNickname, Long memberId) {
        int count = memberMapper.countByNicknameExcludingMember(memberNickname, memberId);
        return count == 0;
    }

    /**
     * 프로필 정보 수정
     */
    public void updateProfile(String memberEmail, MemberProfileUpdateRequest request) {
        Member member = memberMapper.findByEmail(memberEmail)
            .orElseThrow(() -> new CustomException(ErrorCode.NOT_FOUND));

        Long memberId = member.getMemberId();

        // 닉네임이 변경되었는지 확인
        boolean nicknameChanged = !member.getMemberNickname().equals(request.getMemberNickname());

        if (nicknameChanged) {
            // 닉네임 중복 확인
            if (!isNicknameAvailable(request.getMemberNickname(), memberId)) {
                throw new CustomException(ErrorCode.DUPLICATE_NICKNAME);
            }
        }

        // 프로필 정보 업데이트
        int updated = memberMapper.updateProfile(memberId, request);
        if (updated == 0) {
            throw new CustomException(ErrorCode.INTERNAL_SERVER_ERROR);
        }

        // 비밀번호가 입력된 경우 비밀번호 업데이트
        if (request.getMemberPassword() != null && !request.getMemberPassword().isEmpty()) {
            String encodedPassword = passwordEncoder.encode(request.getMemberPassword());
            memberMapper.updatePassword(memberId, encodedPassword);
        }

        log.info("Member profile updated: memberId={}, nicknameChanged={}", memberId, nicknameChanged);
    }

    /**
     * 프로필 파일 ID 업데이트
     */
    public void updateProfileFileId(String memberEmail, Long profileFileId) {
        Member member = memberMapper.findByEmail(memberEmail)
            .orElseThrow(() -> new CustomException(ErrorCode.NOT_FOUND));
        
        Long memberId = member.getMemberId();
        int updated = memberMapper.updateProfileFileId(memberId, profileFileId);
        if (updated == 0) {
            throw new CustomException(ErrorCode.INTERNAL_SERVER_ERROR);
        }
        log.info("Profile file updated: memberId={}, fileId={}", memberId, profileFileId);
    }

    /**
     * Member 엔티티를 MemberProfileResponse로 변환
     */
    private MemberProfileResponse convertToProfileResponse(Member member) {
        return new MemberProfileResponse(
            member.getMemberId(),
            member.getMemberNickname(),
            member.getMemberEmail(),
            member.getMemberBirthDate(),
            member.getGenderCode(),
            member.getPositionCode(),
            member.getGenreCode(),
            null, // mainBand - 별도 조회 필요하면 추가
            member.getActivityAreaCode(),
            member.getIntroContent(),
            member.getProfileFileId(),
            member.getJoinDate(),
            member.getLastLoginDate()
        );
    }
}