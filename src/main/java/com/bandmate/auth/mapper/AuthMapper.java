package com.bandmate.auth.mapper;

import java.util.Optional;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.bandmate.auth.dto.RefreshTokenInfo;
import com.bandmate.auth.entity.Password;

@Mapper
public interface AuthMapper {
	
	
	// 로그아웃 시 블랙리스트 추가
	void insertBlacklist(
				@Param("tokenValue") String tokenValue,
				@Param("expirationTime") String expirationTime,
				@Param("memberId") Long memberId);
	// 블랙리스트 존재 여부 확인
	boolean existsInBlackList(@Param("tokenValue")String token);
	
	// 만료된 블랙리스트 삭제
	int deleteExpiredBlackList();
	
	// 리프레시 토큰 DB에 저장
	void saveRefreshToken(
			@Param("tokenValue") String tokenValue,
			@Param("memberId") Long memberId,
			@Param("expirationTime") String expirationTime
			
	);
	
	// 리프레시 토큰으로 정보 조회
	Optional<RefreshTokenInfo> findRefreshToken(@Param("tokenValue") String tokenValue);
	
	void deleteRefreshToken(@Param("tokenValue") String tokenValue);
	
	void deleteExpiredRefreshTokens();
	
	// 아래는 비밀번호 찾기에 관한 것
	
	void save(Password resetToken);
	
	Optional<Password> findByToken(String token);

	void deleteById(Long id);
	
}


