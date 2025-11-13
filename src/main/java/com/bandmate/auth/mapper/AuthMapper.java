package com.bandmate.auth.mapper;

import java.util.Date;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface AuthMapper {
	
	// 로그아웃 시 블랙리스트 추가
	void insertBlacklist(@Param("tokenValue") String tokenValue, @Param("expirationTime") Date expirationTime, @Param("memberId") Long memberId);
	// 블랙리스트 존재 여부 확인
	boolean existsInBlackList(@Param("tokenValue")String token);
	
	// 만료된 블랙리스트 삭제
	void deleteExpiredBlackList();
}
