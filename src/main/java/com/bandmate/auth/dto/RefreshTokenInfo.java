package com.bandmate.auth.dto;

import java.util.Date;

import lombok.Data;

@Data
public class RefreshTokenInfo {
	
	private	Long refreshTokenSn;
	private Long memberId;
	private String tokenVal;
	private Date expraDt;
}
