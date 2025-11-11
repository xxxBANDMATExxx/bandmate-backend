package com.bandmate.member.mapper;

import org.apache.ibatis.annotations.Mapper;

import com.bandmate.auth.dto.Account;

@Mapper
public interface MemberMapper {
	
	// 회원 등록
	int saveAccount(Account account);
}
