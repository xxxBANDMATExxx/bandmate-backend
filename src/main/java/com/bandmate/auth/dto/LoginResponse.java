package com.bandmate.auth.dto;

import lombok.Data;

@Data
public class LoginResponse {
	private String accessToken;
	private String tokenType;
	private String memberEmail;
	private String memberGrade;
	private String memberNickName;
	private String refreshToken;
	
	public LoginResponse() {}
	
	public LoginResponse(String accessToken,  String tokenType, String memberEmail, String memberGrade, String memberNickName, String refreshToken) {
		this.accessToken = accessToken;
		this.tokenType = tokenType;
		this.memberEmail = memberEmail;
		this.memberGrade = memberGrade;
		this.memberNickName = memberNickName;
		this.refreshToken = refreshToken;
	}
	
	public static LoginResponse of(String accessToken,  String tokenType, String memberEmail, String memberGrade, String memberNickName, String refreshToken) {
		return new LoginResponse(accessToken,  tokenType, memberEmail, memberGrade, memberNickName, refreshToken);
	}
	
}
