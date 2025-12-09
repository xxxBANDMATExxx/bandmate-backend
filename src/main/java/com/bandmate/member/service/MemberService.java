package com.bandmate.member.service;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.bandmate.commoncode.entity.COMTNCD;
import com.bandmate.commoncode.mapper.CommonCodeMapper;
import com.bandmate.exception.CustomException;
import com.bandmate.exception.ErrorCode;
import com.bandmate.file.dto.FileResponseDTO;
import com.bandmate.file.service.FileService;
import com.bandmate.member.dto.MemberProfileResponse;
import com.bandmate.member.dto.MemberProfileUpdateRequest;
import com.bandmate.member.entity.Member;
import com.bandmate.member.mapper.MemberMapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class MemberService {

    private final MemberMapper memberMapper;
    private final CommonCodeMapper commonCodeMapper;
    private final PasswordEncoder passwordEncoder;
    private final FileService fileService;

    /**
     * 회원 프로필 조회
     * ✅ 수정: 포지션/지역 코드 → 이름 변환 추가
     */
    public MemberProfileResponse getMemberProfile(String memberEmail) {
        Member member = memberMapper.findByEmail(memberEmail)
            .orElseThrow(() -> new CustomException(ErrorCode.NOT_FOUND));

        // 1. 기본 응답 생성 (변환 전)
        MemberProfileResponse baseResponse = convertToProfileResponse(member);
        
        // 2. 코드 → 이름 변환
        String genderName = convertCodeToName(member.getGenderCode());
        String activityAreaName = convertCodeToName(member.getActivityAreaCode());
        
        // 3. 포지션 배열 변환 (쉼표 구분 → 리스트)
        List<String> positionCodes = parsePositionCodes(member.getPositionCode());
        List<String> positionNames = positionCodes.stream()
            .map(this::convertCodeToName)
            .collect(Collectors.toList());
        
        // 4. 변환된 값 추가하여 반환
        String profileImgUrl = null;
        try {
            // "MBR" 테이블의 memberId에 해당하는 파일 조회
            List<FileResponseDTO> files = fileService.getFilesByTarget(
                String.valueOf(member.getMemberId()), 
                "MBR"
            );
            if (files != null && !files.isEmpty()) {
                profileImgUrl = files.get(0).getFilePath();
            }
        } catch (Exception e) {
            log.warn("이미지 조회 실패: {}", e.getMessage());
        }
        
        return baseResponse.withConvertedNames(
            genderName,
            activityAreaName,
            positionCodes,
            positionNames,
            profileImgUrl
        );
    }
    public void updateProfileImage(String memberEmail, MultipartFile file) {
        Member member = memberMapper.findByEmail(memberEmail)
            .orElseThrow(() -> new CustomException(ErrorCode.NOT_FOUND));  
        
        // 1. FileService를 호출하여 파일 저장 (String ID 반환)
        String fileIdx = fileService.saveFiles(
            file, 
            String.valueOf(member.getMemberId()), // 타겟 ID
            "MBR",                                // 테이블명
            "PROFILE"                             // 타입코드
        );

        // 2. 반환받은 fileIdx를 Member 테이블에 업데이트
        int updated = memberMapper.updateProfileFileId(member.getMemberId(), fileIdx);
        
        // 3. 기등록되어 있던 db file 삭제
        fileService.deleteFileById(member.getProfileFileId());
        
        if (updated == 0) {
            throw new CustomException(ErrorCode.INTERNAL_SERVER_ERROR);
        }
        
        log.info("프로필 이미지 업데이트 완료: memberId={}, fileIdx={}", member.getMemberId(), fileIdx);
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
    public void updateProfileFileId(String memberEmail, String profileFileId) {
        Member member = memberMapper.findByEmail(memberEmail)
            .orElseThrow(() -> new CustomException(ErrorCode.NOT_FOUND));
        
        Long memberId = member.getMemberId();
        int updated = memberMapper.updateProfileFileId(memberId, profileFileId);
        if (updated == 0) {
            throw new CustomException(ErrorCode.INTERNAL_SERVER_ERROR);
        }
        log.info("Profile file updated: memberId={}, fileId={}", memberId, profileFileId);
    }

    // ============================================================
    // Private 헬퍼 메서드
    // ============================================================

    /**
     * Member 엔티티를 MemberProfileResponse로 변환
     */
    private MemberProfileResponse convertToProfileResponse(Member member) {
        return MemberProfileResponse.withoutConversion(
            member.getMemberId(),
            member.getMemberNickname(),
            member.getMemberEmail(),
            member.getMemberBirthDate(),
            member.getGenderCode(),
            member.getPositionCode(),
            member.getActivityAreaCode(),
            member.getIntroContent(),
            null, // mainBand - 별도 조회 필요하면 추가
            member.getProfileFileId(),
            member.getJoinDate(),
            member.getLastLoginDate()
        );
    }
    
    /**
     * 포지션 코드 문자열을 배열로 변환
     * 예: "position_02,position_04" → ["position_02", "position_04"]
     */
    private List<String> parsePositionCodes(String positionCode) {
        if (positionCode == null || positionCode.trim().isEmpty()) {
            return Collections.emptyList();
        }
        
        return Arrays.stream(positionCode.split(","))
            .map(String::trim)
            .filter(code -> !code.isEmpty())
            .collect(Collectors.toList());
    }
    
    /**
     * 공통코드를 이름으로 변환
     * 예: "gender_01" → "남성"
     */
    private String convertCodeToName(String code) {
        if (code == null || code.trim().isEmpty()) {
            return null;
        }
        
        try {
            COMTNCD commonCode = commonCodeMapper.selectCommonCodeByCode(code);
            return (commonCode != null) ? commonCode.getCommonCodeName() : code;
        } catch (Exception e) {
            log.warn("Failed to convert code to name: {}", code, e);
            return code;  // 변환 실패 시 코드 그대로 반환
        }
    }
    /**
     * 회원 ID로 프로필 조회
     * ✅ 다른 사용자의 공개 프로필 조회용
     */
    public MemberProfileResponse getMemberProfileById(Long memberId) {
        Member member = memberMapper.findById(memberId)
            .orElseThrow(() -> new CustomException(ErrorCode.NOT_FOUND));

        // 기본 응답 생성
        MemberProfileResponse baseResponse = convertToProfileResponse(member);
        
        // 코드 → 이름 변환
        String genderName = convertCodeToName(member.getGenderCode());
        String activityAreaName = convertCodeToName(member.getActivityAreaCode());
        
        // 포지션 배열 변환
        List<String> positionCodes = parsePositionCodes(member.getPositionCode());
        List<String> positionNames = positionCodes.stream()
            .map(this::convertCodeToName)
            .collect(Collectors.toList());
        
        String profileImgUrl = null;
        try {
            List<FileResponseDTO> files = fileService.getFilesByTarget(
                String.valueOf(memberId), 
                "MBR"
            );
            if (files != null && !files.isEmpty()) {
                profileImgUrl = files.get(0).getFilePath();
            }
        } catch (Exception e) {
            log.warn("이미지 조회 실패: {}", e.getMessage());
        }
        
        // 변환된 값 추가하여 반환
        return baseResponse.withConvertedNames(
            genderName,
            activityAreaName,
            positionCodes,
            positionNames,
            profileImgUrl
        );
    }
}