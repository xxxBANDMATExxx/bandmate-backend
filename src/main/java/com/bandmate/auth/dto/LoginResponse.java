package com.bandmate.auth.dto;

import lombok.Data;

@Data
public class LoginResponse {
	private String accessToken;
	private String tokenType;
	private String memberEmail;
	private String memberGrade;
	
	public LoginResponse() {}
	
	public LoginResponse(String accessToken,  String tokenType, String memberEmail, String memberGrade) {
		this.accessToken = accessToken;
		this.tokenType = tokenType;
		this.memberEmail = memberEmail;
		this.memberGrade = memberGrade;
		
	}
	
	public static LoginResponse of(String accessToken,  String tokenType, String memberEmail, String memberGrade) {
		return new LoginResponse(accessToken,  tokenType, memberEmail, memberGrade);
	}
}
