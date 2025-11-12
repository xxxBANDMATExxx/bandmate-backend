package com.bandmate.member.mapper;

import java.util.Optional;

import org.apache.ibatis.annotations.Mapper;

import com.bandmate.auth.dto.Account;
import com.bandmate.member.entity.Member;

@Mapper
public interface MemberMapper {
	
	// 회원 등록
	int saveAccount(Account account);

	Optional<Member> findByEmail(String memberEmail);
	
}
