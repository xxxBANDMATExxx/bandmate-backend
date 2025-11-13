package com.bandmate.auth.service;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bandmate.auth.dto.Account;
import com.bandmate.auth.mapper.AuthMapper;
import com.bandmate.exception.CustomException;
import com.bandmate.exception.ErrorCode;
import com.bandmate.member.mapper.MemberMapper;
import com.bandmate.security.utils.JwtProvider;

import lombok.RequiredArgsConstructor;

@Service
@Transactional
@RequiredArgsConstructor
public class AuthService {
	@Qualifier("passwordEncoder")
	private final PasswordEncoder passwordEncoder;
	private final MemberMapper memberMapper;
	private final AuthMapper authMapper;
	private final JwtProvider jwtProvider;
	
	public Account join(Account account) {
		
		String password = account.getMemberPassword();
		
		var saveAccount = Account.builder()
								 .memberEmail(account.getMemberEmail())
								 .memberPassword(passwordEncoder.encode(password))
								 .nickname(account.getNickname())
								 .birthDate(account.getBirthDate())
								 .build();
		memberMapper.saveAccount(saveAccount);
		
		return saveAccount; 
	}
	public void logout(String accessToken) {
		if(!jwtProvider.validateToken(accessToken)) {
			throw new CustomException(ErrorCode.INVALID_TOKEN);
		}
		
		if(authMapper.existsInBlackList(accessToken)) {
			return;
		}
		
		String email = jwtProvider.getMemberEmailFromToken(accessToken);
		
		Date expirationDate = jwtProvider.getExpirationDate(accessToken);
		LocalDateTime expirationTime = expirationDate.toInstant()
													 .atZone(ZoneId.systemDefault())
													 .toLocalDateTime();
		
//		authMapper.insertBlacklist(accessToken,  ,expirationTime );
	}
}
