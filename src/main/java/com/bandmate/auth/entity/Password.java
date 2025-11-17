package com.bandmate.auth.entity;

import java.time.LocalDateTime;

import com.bandmate.member.entity.Member;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class Password {
		private Long id;					// TOKEN_SN
		private String token; 				// TOKEN_VAL
		private Member member;  			// MBR_ID
		private LocalDateTime expiryDate; 	// EXPRA_DT
	
	public Password() {}	
		
	public Password(String token,Member member,LocalDateTime expiryDate) {
		this.token = token;
		this.member = member;
		this.expiryDate = expiryDate;
	}	
		
	public boolean isExpired() {
		return LocalDateTime.now().isAfter(this.expiryDate);
	}
}
