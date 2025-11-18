package com.bandmate.common.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;

import java.time.LocalDateTime;

/**
 * API 공통 응답 클래스
 * @param <T> 응답 데이터의 타입 (성공 시) 또는 오류 상세 (실패 시)
 */
@Getter
// 널(null)이 아닌 필드만 JSON 직렬화에 포함
@JsonInclude(JsonInclude.Include.NON_NULL) 
public class ApiResponse<T> {

    private final LocalDateTime timestamp;
    private final String status;      // "success" 또는 "error"
    private final int httpCode;       // HTTP 상태 코드 (예: 200, 404)
    private final String message;     // 응답 메시지 (예: "OK", "사용자를 찾을 수 없습니다.")
    private final String path;        // 요청된 URI
    private final T data;             // 실제 응답 데이터 (성공 시) 또는 오류 상세 내역 (실패 시)

    // 비공개 생성자 (정적 팩토리 메소드를 통해서만 생성)
    private ApiResponse(String status, int httpCode, String message, String path, T data) {
        this.timestamp = LocalDateTime.now(); // 응답 생성 시간 자동 할당
        this.status = status;
        this.httpCode = httpCode;
        this.message = message;
        this.path = path;
        this.data = data;
    }

    // --- 성공 응답 (데이터 포함) ---

    /**
     * 200 OK 응답
     * @param data 응답 데이터
     * @param path 요청 경로
     */
    public static <T> ApiResponse<T> success(T data, String path) {
        return new ApiResponse<>("success", 200, "OK", path, data);
    }

    /**
     * 201 Created 응답
     * @param data 생성된 데이터
     * @param path 요청 경로
     */
    public static <T> ApiResponse<T> created(T data, String path) {
        return new ApiResponse<>("created", 201, "Created", path, data);
    }

    // --- 실패 응답 (데이터 없음) ---

    /**
     * 실패 응답 (데이터 본문 없음, 예: 404, 500)
     * @param httpCode HTTP 상태 코드
     * @param message 오류 메시지
     * @param path 요청 경로
     */
    public static <T> ApiResponse<T> error(int httpCode, String message, String path) {
        return new ApiResponse<>("error", httpCode, message, path, null);
    }

    // --- 실패 응답 (데이터 포함) ---

    /**
     * 실패 응답 (데이터 본문 포함, 예: 400 Validation Error)
     * @param httpCode HTTP 상태 코드
     * @param message 오류 메시지
     * @param path 요청 경로
     * @param data 오류 상세 내역 (예: List<ValidationError>)
     */
    public static <T> ApiResponse<T> errorWithData(int httpCode, String message, String path, T data) {
        return new ApiResponse<>("error", httpCode, message, path, data);
    }
}