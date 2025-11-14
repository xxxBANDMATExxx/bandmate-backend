package com.bandmate.auth.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ReissueResponse {
	private String accessToken;
	private String tokenType ="Bearer";
	private String refreshToken;
}
