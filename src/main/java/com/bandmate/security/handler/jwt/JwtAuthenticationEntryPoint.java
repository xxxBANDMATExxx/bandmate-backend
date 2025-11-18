package com.bandmate.security.handler.jwt;

import java.io.IOException;

import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import com.bandmate.common.response.ApiResponse;
import com.bandmate.exception.ErrorCode;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;


@Component
@Slf4j
@RequiredArgsConstructor
public class JwtAuthenticationEntryPoint implements AuthenticationEntryPoint {
	private final ObjectMapper objectMapper;
	@Override
	public void commence(HttpServletRequest request, HttpServletResponse response,
						 AuthenticationException authException) throws IOException, ServletException {
		
		// 1. 에러 로그 남기기 (서버 콘솔 확인용)
        log.error("인증 실패 (401 Unauthorized) - Message: {}, Path: {}", authException.getMessage(), request.getRequestURI());

        // 2. 사용할 에러 코드 선택 (ErrorCode.UNAUTHORIZED)
        ErrorCode errorCode = ErrorCode.UNAUTHORIZED;

        // 3. HTTP 응답 헤더 설정 (JSON형식, UTF-8 인코딩)
        response.setContentType("application/json;charset=UTF-8");
        
        // 4. HTTP 상태 코드 설정 (401)
        // ErrorCode에 정의된 status() 메서드를 사용합니다.
        response.setStatus(errorCode.status().value());

        // 5. 공통 응답 객체(ApiResponse) 생성
        // ErrorCode에 정의된 message() 메서드를 사용합니다.
        ApiResponse<?> errorResponse = ApiResponse.error(errorCode.code(), errorCode.message(), request.getRequestURI());

        // 6. Java 객체 -> JSON 문자열 변환 (Jackson ObjectMapper 사용)
        
        String jsonString = objectMapper.writeValueAsString(errorResponse);
        
        // 7. 응답 전송 (수동 쓰기)
        response.getWriter().write(jsonString);
		
	}
}
