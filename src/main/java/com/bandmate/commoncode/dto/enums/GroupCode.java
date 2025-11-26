package com.bandmate.commoncode.dto.enums;

import java.util.Arrays;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * GroupCode 코드 정의
 * <p>
 * DB GroupCode를 관리하는 Enum 클래스
 * </p>
 */
public enum GroupCode {

	/* ==================== GroupCode ==================== */

	/** 외부 API 응답 지연 */
	// 스튜디오 관련 그룹
    STUDIO_ROOM_TYPE("comm_group_01", "스튜디오 방 종류 코드"),
    STUDIO_FACILITY("comm_group_02", "스튜디오 시설정보 코드"),
    STUDIO_REG_STATUS("comm_group_14", "스튜디오 등록 상태 코드"),
    RESERVATION_STATUS("comm_group_11", "스튜디오 예약 상태 코드"),

    // 회원/인증 관련 그룹
    GENDER("comm_group_03", "성별 구분 코드"),
    AGE_CATEGORY("comm_group_04", "나이 카테고리 코드"),
    USER_AUTHORITY("comm_group_08", "사이트회원권한코드"),
    JOIN_STATUS("comm_group_09", "가입 상태 코드"),

    // 밴드, 게스트 관련 그룹
    BAND_POSITION("comm_group_05", "밴드 포지션 코드"),
    CONFIRMED_POSITION("comm_group_10", "확정 포지션 코드"),
    BAND_ROLE("comm_group_13", "밴드원 직책 코드"),

    // 지역/게시글/거래 관련 그룹
    REGION("comm_group_06", "활동 지역 코드"),
    MUSIC_GENRE("comm_group_07", "음악 장르 코드"),
    POST_TYPE("comm_group_15", "게시글 구분 코드"),
    INSTRUMENT_TYPE("comm_group_16", "중고악기 종류 코드"),
    INSTRUMENT_TRADE_TYPE("comm_group_17", "중고악기 타입 코드"),
    TRADE_REGION("comm_group_18", "중고악기 지역 코드"); // 요청하신 중고악기 지역 코드

	private final String groupCode;
    private final String description;
    
    // Enum 상수를 필드명(String)을 키로 사용하여 저장하는 캐시 맵
    private static final Map<String, GroupCode> BY_NAME_MAP = 
            Arrays.stream(GroupCode.values())
                  .collect(Collectors.toMap(
                      code -> code.name().toUpperCase(), 
                      Function.identity()
                  ));

    GroupCode(String groupCode, String description) {
        this.groupCode = groupCode;
        this.description = description;
    }

    public String getGroupCode() {
        return groupCode;
    }

    public String getDescription() {
        return description;
    }
    
   
    /**
     * Enum 필드 이름(예: "STUDIO_ROOM_TYPE")을 기반으로 실제 그룹 코드 값(예: "comm_group_01")을 조회합니다.
     * 이 메서드는 초기화 시 생성된 맵(Map)을 사용하여 조회 성능을 최적화했습니다.
     * * @param enumName Enum 필드 이름 (String 타입, 대소문자 무관)
     * @return 해당 그룹 코드 값 (String)
     * @throws IllegalArgumentException 일치하는 필드가 없을 경우 예외 발생
     */
    public static String getGroupCodeByName(String enumName) {
        if (enumName == null || enumName.trim().isEmpty()) {
            throw new IllegalArgumentException("Enum 필드 이름은 null이거나 비어있을 수 없습니다.");
        }
        
        // 맵에서 대문자로 변환된 키를 사용하여 조회 (조회 성능 최적화)
        GroupCode code = BY_NAME_MAP.get(enumName.trim().toUpperCase());
        
        if (code == null) {
             throw new IllegalArgumentException("유효하지 않은 그룹 코드 이름: " + enumName);
        }
        
        return code.groupCode;
    }
}