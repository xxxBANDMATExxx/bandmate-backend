package com.bandmate.member.mapper;

import java.util.Optional;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.bandmate.auth.dto.Account;
import com.bandmate.member.dto.MemberProfileUpdateRequest;
import com.bandmate.member.entity.Member;

@Mapper
public interface MemberMapper {
	
	// 회원가입시 닉네임 중복확인
	int findMemberNickname(String memberNickname);
	// 회원 등록
	int saveAccount(Account account);
	
	// 이메일로 회원 조회
	void resetPassword(@Param("memberId") Long memberId, @Param("newPassword") String newPassword);

	Optional<Member> findByEmail(@Param("memberEmail") String memberEmail);
	
	// 회원 ID로 조회
    Optional<Member> findById(@Param("memberId") Long memberId);
	
	// 닉네임 중복 확인
	int countByNickname(@Param("memberId") Long memberId);
	
	// 닉네임 중복 확인
	int countByNicknameExcludingMember(@Param("memberNickname") String memberNickname, @Param("memberId") Long memberId);
	
	// 프로필 정보 수정
	int updateProfile(@Param("memberId") Long memberId, @Param("request") MemberProfileUpdateRequest request);
	
	// 비밀번호 수정
	int updatePassword(@Param("memberId") Long memberId, @Param("memberPassword") String encodedPassword);
	
	// 프로필 파일 ID 업데이트
	int updateProfileFileId(@Param("memberId") Long memberId, @Param("profileFileId") String profileFileId);
>>>>>>> refs/heads/develop
}
