package com.bandmate.exception;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.bandmate.common.response.ApiResponse;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {
	
	/**
	 * 유효성 검사(spring validation) 예외처리
	 * @param ex
	 * @param request
	 * @return ResponseEntity
	 */
	@ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<List<Map<String,String>>>> handleValidationExceptions(MethodArgumentNotValidException ex, HttpServletRequest request) {
		String uri = request.getRequestURI();
		
		StackTraceElement[] stackTrace = ex.getStackTrace();
		StackTraceElement origin = stackTrace[0];
		log.error("[Exception] {}\n[Method]:{} ({}:{}) - message={}"
				  , origin.getClassName()
				  , origin.getMethodName()
				  , origin.getFileName()
				  , origin.getLineNumber()
				  , ex.getMessage()
		);
        // 1. ValidationError 리스트 생성
        List<Map<String,String>> errors = ex.getBindingResult().getFieldErrors().stream()
																                .map(fieldError -> Map.of(
																                							   "field", 	fieldError.getField()
																                							 , "message",	fieldError.getDefaultMessage()
																                ))
																                .collect(Collectors.toList());

        // 2. ApiResponse.errorWithData 사용
        ApiResponse<List<Map<String,String>>> response = ApiResponse.errorWithData(
                400,
                "입력값이 유효하지 않습니다.",
                uri,
                errors
        );

        return ResponseEntity.badRequest().body(response);
    }
	
	/**
	 * 사용자 예외처리
	 * @param CustomException
	 * @param request
	 * @return ResponseEntity
	 */
	@ExceptionHandler(BaseException.class)
	public ResponseEntity<ApiResponse<?>> handleValidationExceptions(BaseException ex, HttpServletRequest request) {
		
		String uri = request.getRequestURI();
		
		StackTraceElement[] stackTrace = ex.getStackTrace();
		StackTraceElement origin = stackTrace[0];
		log.error("[Exception] {}\n[Method]:{} ({}:{}) - message={}"
				  , origin.getClassName()
				  , origin.getMethodName()
				  , origin.getFileName()
				  , origin.getLineNumber()
				  , ex.getMessage()
		);
		ErrorCode errorCode = ex.getErrorCode();
		ApiResponse<String> response = ApiResponse.error(
				errorCode.status().value(),
				ex.getMessage(),
				uri
		);
		
		return ResponseEntity.internalServerError().body(response);
	}
	/**
	 * 전체 예외처리
	 * @param ex
	 * @param request
	 * @return ResponseEntity
	 */
	@ExceptionHandler(Exception.class)
	public ResponseEntity<ApiResponse<?>> handleValidationExceptions(Exception ex, HttpServletRequest request) {
		
		String uri = request.getRequestURI();
		
		StackTraceElement[] stackTrace = ex.getStackTrace();
		StackTraceElement origin = stackTrace[0];
		log.error("[Exception] {}\n[Method]:{} ({}:{}) - message={}"
				, origin.getClassName()
				, origin.getMethodName()
				, origin.getFileName()
				, origin.getLineNumber()
				, ex.getMessage()
				);
		
		ApiResponse<String> response = ApiResponse.error(
				500,
				"관리자에게 문의하세요",
				uri
				);
		
		return ResponseEntity.internalServerError().body(response);
	}
}
