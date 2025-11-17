package com.bandmate.member.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MemberPasswordChangeRequest {

	// 현재 비밀번호
		@NotBlank(message = "현재 비밀번호를 입력해주세요.")
	    private String currentPassword;
		
		// 새 비밀번호 (보안 규칙 적용)
		@NotBlank(message = "새 비밀번호를 입력해주세요.")
		@Pattern(regexp = "^(?=.*[a-zA-Z])(?=.*[0-9])(?=.*[!@#$%^&*])(?=.{8,16})$",
				message = "비밀번호는 8~16자의 영문 대소문자, 숫자, 특수문자를 포함해야 합니다.")
	    private String newPassword;
		
		// 새 비밀번호 확인
		@NotBlank(message = "새 비밀번호 확인을 입력해주세요.")
		@Size(min = 8, max = 16, message = "새 비밀번호 확인은 8~16자로 입력해야 합니다.")
	    private String confirmNewPassword;
}
