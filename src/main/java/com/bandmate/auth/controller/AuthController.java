package com.bandmate.auth.controller;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.stream.Collectors;

import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.bandmate.auth.dto.Account;
import com.bandmate.auth.dto.LoginRequest;
import com.bandmate.auth.dto.LoginResponse;
import com.bandmate.auth.dto.ReissueRequest;
import com.bandmate.auth.dto.ReissueResponse;
import com.bandmate.auth.dto.RequestResetPassword;
import com.bandmate.auth.dto.ResetPassword;
import com.bandmate.auth.service.AuthService;
import com.bandmate.common.response.ApiResponse;
import com.bandmate.exception.CustomException;
import com.bandmate.exception.ErrorCode;
import com.bandmate.security.model.CustomUserDetails;
import com.bandmate.security.utils.JwtProvider;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import java.util.Map;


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
		var memberNickName = principal.getMemberInfo().getMemberNickname();
		var role = authentication.getAuthorities().stream().map(GrantedAuthority::getAuthority)
														   .collect(Collectors.joining(","));
		String jwtAccessToken = jwtProvider.createAccessToken(memberEmail , role);
		String jwtRefreshToken = jwtProvider.createRefreshToken(memberEmail);
		
		Long memberId = principal.getMemberInfo().getMemberId();
		Date expirationDate = jwtProvider.getExpirationDate(jwtRefreshToken);
		SimpleDateFormat datetimeFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		
		authService.saveRefreshToken(jwtRefreshToken, memberId , datetimeFormat.format(expirationDate));
		
		return ResponseEntity
					  .ok()
					  .header("Authorization", "Bearer " + jwtAccessToken)
					  .body(ApiResponse.success( LoginResponse.of(jwtAccessToken ,"Bearer", memberEmail, role, memberNickName, jwtRefreshToken) , "로그인 성공"));
	}
	@PostMapping("/logout")
	public ResponseEntity<?> logout(HttpServletRequest request){
		
		String bearerToken = request.getHeader("Authorization");
		
		if(!StringUtils.hasText(bearerToken) || !bearerToken.startsWith("Bearer ")) {
			throw new CustomException(ErrorCode.TOKEN_NOT_FOUND);
		}
		
		String accessToken = bearerToken.substring(7);
		
		authService.logout(accessToken);
		
		return ResponseEntity
						.ok()
					    .body(ApiResponse.success(null, "로그아웃 성공"));
	}
	// 토큰 재발급
	@PostMapping("/reissue")
	public ResponseEntity<?> reissue(@Valid @RequestBody ReissueRequest reissueRequest, HttpServletRequest request){
		
		ReissueResponse reponse = authService.reissue(reissueRequest);
		
		return ResponseEntity
						.ok()
						.body(ApiResponse.success(reponse, "토큰 재발급 성공"));
	}
	
	// 비밀번호 찾기 (이메일 인증)
	@PostMapping("/password-reset-request")
	public ResponseEntity<?> requestPasswordRest(@RequestBody RequestResetPassword requestResetPassword){
		authService.sendPasswordResetEmail(requestResetPassword);
		return ResponseEntity.ok("비밀번호 재설정 이메일을 발송했습니다.");
	}
	// 비밀번호 재설정
	@PatchMapping("/reset-password")
	public ResponseEntity<?> resetPassword(@RequestBody @Valid ResetPassword resetPassword){
		authService.resetPassword(resetPassword);
		return ResponseEntity.ok("비밀번호가 성공적으로 재설정되었습니다.");
	}
	
	
	@GetMapping("/me")
	public ResponseEntity<?> getCurrentUser() {
	    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
	    CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
	    
	    Long memberId = userDetails.getMemberInfo().getMemberId();
	    
	    Map<String, Object> userInfo = Map.of("memberId", memberId);
	    
	    return ResponseEntity.ok()
	        .body(ApiResponse.success(userInfo, "현재 사용자 정보"));
	}
	
}
	







