package com.bandmate.auth.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.bandmate.auth.dto.Account;
import com.bandmate.auth.service.AuthService;
import com.bandmate.common.response.ApiResponse;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
	
	private final AuthService authService;

	@PostMapping("/join")
	public ResponseEntity<?> join(@Valid @RequestBody Account account, HttpServletRequest request){
		
		authService.join(account);
		
		return ResponseEntity
					.ok()
					.body(ApiResponse.created(account, request.getRequestURI()));
	}
}
