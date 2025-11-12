package com.bandmate.auth.service;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bandmate.auth.dto.Account;
import com.bandmate.member.mapper.MemberMapper;

import lombok.RequiredArgsConstructor;

@Service
@Transactional
@RequiredArgsConstructor
public class AuthService {
	@Qualifier("passwordEncoder")
	private final PasswordEncoder passwordEncoder;
	private final MemberMapper memberMapper;
	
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
}
