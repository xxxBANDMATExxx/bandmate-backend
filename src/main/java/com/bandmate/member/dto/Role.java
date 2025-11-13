package com.bandmate.member.dto;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum Role {
	/** 관리자 */
    ROLE_ADMIN("관리자", "grade_01"),
    /** 일반회원 */
    ROLE_USER("일반회원", "grade_02");

    private final String gradeName; 
    private final String code;       

    /**
     * db 사이트권한코드로 Enum을 찾는 메서드
     * 예: Role.findByCode("grade_01") -> ROLE_ADMIN 반환
     */
    public static Role findByCode(String code) {
        for (Role role : values()) {
            if (role.getCode().equals(code)) {
                return role;
            }
        }
        return ROLE_USER; // 매칭되는게 없으면 기본값(일반회원) 리턴
    }
}
