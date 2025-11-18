package com.bandmate.studio.dto;

public record BookerInfoDTO(
    Long memberId,
    String nickname,
    String email
) {}