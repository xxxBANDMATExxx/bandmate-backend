package com.bandmate.auth.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.ToString;

@Getter
@ToString
public class ReissueRequest {
	
	@NotBlank(message ="리프레시 토큰은 필수 입력값입니다.")
	private String refreshToken;
}
