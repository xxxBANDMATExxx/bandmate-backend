package com.bandmate.member.mapper;

import java.util.Optional;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.bandmate.auth.dto.Account;
import com.bandmate.member.entity.Member;

@Mapper
public interface MemberMapper {
	
	// 회원 등록
	int saveAccount(Account account);
	
	// 이메일로 회원 조회
	Optional<Member> findByEmail(String memberEmail);

	void updatePassword(@Param("memberId") Long memberId, @Param("newPassword") String newPassword);
}
