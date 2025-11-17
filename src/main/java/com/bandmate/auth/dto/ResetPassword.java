package com.bandmate.auth.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class ResetPassword {
	@NotBlank(message = "유효하지 않은 접근입니다. (토큰 누락)")
	private String token;
	@NotBlank(message = "새 비밀번호를 입력해주세요.")
	private String newPassword;
	@NotBlank(message = "비밀번호 확인을 입력해주세요.")
	private String confirmNewPassword;
}
