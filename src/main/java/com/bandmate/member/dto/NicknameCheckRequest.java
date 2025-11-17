package com.bandmate.member.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record NicknameCheckRequest(
    @NotBlank(message = "닉네임을 입력해주세요.")
    @Pattern(regexp = "^[a-zA-Z가-힣0-9]{1,8}$",
            message = "닉네임은 한글, 영문, 숫자만 사용 가능하며 8자 이하로 입력하세요.")
    String memberNickname
) {}

record NicknameCheckResponse(
    boolean available,
    String message
) {}