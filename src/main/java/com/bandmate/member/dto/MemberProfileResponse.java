package com.bandmate.member.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record MemberProfileResponse(
    Long memberId,
    String memberNickname,
    String memberEmail,
    LocalDate memberBirthDate,
    String genderCode,
    String positionCode,
    String genreCode,
    String mainBand,
    String activityAreaCode,
    String introContent,
    Long profileFileId,
    LocalDateTime joinDate,
    LocalDateTime lastLoginDate
) {}