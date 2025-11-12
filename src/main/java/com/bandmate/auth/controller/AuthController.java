package com.bandmate.auth.controller;

import java.util.stream.Collectors;

import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.web.authentication.HttpMessageConverterAuthenticationSuccessHandler.AuthenticationSuccess;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.bandmate.auth.dto.Account;
import com.bandmate.auth.dto.LoginRequest;
import com.bandmate.auth.dto.LoginResponse;
import com.bandmate.auth.service.AuthService;
import com.bandmate.common.response.ApiResponse;
import com.bandmate.security.model.CustomUserDetails;
import com.bandmate.security.utils.JwtProvider;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
	
	private final AuthService authService;
	private final AuthenticationManager authenticationManager;
	private final JwtProvider jwtProvider; 

	@PostMapping("/join")
	public ResponseEntity<?> join(@Valid @RequestBody Account account, HttpServletRequest request){
		
		authService.join(account);
		
		return ResponseEntity
					.ok()
					.body(ApiResponse.created(account, request.getRequestURI()));
	}
	
	@PostMapping("/login")
	public ResponseEntity<?> login(@Valid @RequestBody LoginRequest loginRequest, HttpServletRequest request){
		
		
		Authentication authentication = authenticationManager.authenticate(
				new UsernamePasswordAuthenticationToken(loginRequest.getMemberEmail(), loginRequest.getMemberPassword())
		);
		
		var principal = (CustomUserDetails) authentication.getPrincipal();
		
		var memberEmail = principal.getUsername();
		var role = authentication.getAuthorities().stream().map(GrantedAuthority::getAuthority)
														   .collect(Collectors.joining(","));
		String jwtToken = jwtProvider.createToken(memberEmail , role);
		
		return ResponseEntity
					  .ok()
					  .header("Authorization", "Bearer " + jwtToken)
					  .body(ApiResponse.success( LoginResponse.of(jwtToken, "Bearer", memberEmail, role) , "로그인 성공"));
	}
}







