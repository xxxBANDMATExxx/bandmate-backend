package com.bandmate.member.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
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
public class MemberProfileUpdateRequest {
	
	@NotBlank(message = "닉네임을 입력해주세요.")
	@Pattern(regexp = "^[a-zA-Z가-힣0-9]{1,8}$",
			message = "닉네임은 한글, 영문, 숫자만 사용 가능하며 8자 이하로 입력하세요.")
	private String memberNickname;
	
	@Pattern(regexp = "^(?=.*[a-zA-Z])(?=.*[0-9])(?=.*[!@#$%^&*])(?=.{8,16})$",
			message = "비밀번호는 8~16자의 영문 대소문자, 숫자, 특수문자를 포함해야 합니다.")
	private String memberPassword;
	
	@NotNull(message = "생년월일을 선택하세요")
	@Past(message = "미래 날짜는 선택할 수 없습니다.")
	private LocalDate memberBirthDate;
	
	@NotBlank(message = "성별을 선택하세요")
    private String genderCode;
    
    @NotBlank(message = "주요 연주 악기를 선택하세요.")
    private String positionCode;
    
    @NotBlank(message = "주요 활동 장르를 선택하세요.")
    private String genreCode;
    
    private String mainBand;
    
    @NotBlank(message = "활동 지역(도/시)를 선택하세요")
    private String activityAreaCode;
    
//    @NotBlank(message = "세부 지역(군/구)를 선택하세요")
//    private String state;
    
    @NotBlank(message = "자기소개를 입력해주세요.")
    private String introContent;
    private Long profileFileId;
    private String profileImageUrl;

}
