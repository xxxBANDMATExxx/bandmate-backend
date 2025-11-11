package com.bandmate.member.controller;

import java.util.HashMap;

import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.bandmate.common.response.ApiResponse;

import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/member")
public class MemberController {

	@GetMapping("/info")
	public ResponseEntity<?> getUserInfo(@RequestParam(name = "id") String userId, HttpServletRequest request) {
		
		var userInfo = new HashMap<String, String>();
		userInfo.put("userId", userId);
		
		return ResponseEntity.status(HttpStatusCode.valueOf(200))
							 .body( 
									 ApiResponse.success(userInfo, request.getRequestURI())
							  );
	}
	/*
	 * 안좋은 예시 응답시 (REST HTTP RESPONSE) DATA만 응답
	@GetMapping("/info")
	public Map<String, String> getUserInfo(@RequestParam(name = "id") String userId) {
		
		var userInfo = new HashMap<String, String>();
		userInfo.put("userId", userId);
		
		return userInfo;
	}
	*/
}
