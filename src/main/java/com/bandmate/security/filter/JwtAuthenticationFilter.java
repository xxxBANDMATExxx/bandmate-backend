package com.bandmate.security.filter;

import java.io.IOException;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import com.bandmate.auth.mapper.AuthMapper;
import com.bandmate.security.model.CustomUserDetails;
import com.bandmate.security.service.CustomUserDetailsService;
import com.bandmate.security.utils.JwtProvider;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

	private final JwtProvider jwtProvider;
    private final CustomUserDetailsService customUserDetailsService;
	private final AuthMapper authMapper;
	
	
	private String resolveToken(HttpServletRequest request) {
		String bearerToken = request.getHeader("Authorization");
		
		if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
			return bearerToken.substring(7);
		}
		return null;
	}
	
	@Override
	protected void doFilterInternal(HttpServletRequest request,HttpServletResponse response,FilterChain filterChain) throws ServletException, IOException {
		String jwt = resolveToken(request);
		log.info(">>{}", jwt);
		try {
			if(jwt != null && jwtProvider.validateToken(jwt)) {
				
				if(authMapper.existsInBlackList(jwt)) {
					log.warn("로그아웃된 토큰으로 접근 시도 : {}", jwt);
					
					throw new IllegalAccessException("이미 로그아웃 된 토큰");
				}
				
				String email = jwtProvider.getMemberEmailFromToken(jwt);

			    var userDetails = (CustomUserDetails) customUserDetailsService.loadUserByUsername(email);
			    
			    
				Authentication authentication = new UsernamePasswordAuthenticationToken(userDetails.getMemberInfo(), null , userDetails.getAuthorities());
				//log.info("인증성공 : {}님의 토큰이 SecurityContext에 저장", authentication.getName());
				
				SecurityContextHolder.getContext().setAuthentication(authentication);
			}
		} 	catch ( Exception ex) {
			log.error("JMT 인증 에러 : {}", ex.getMessage());
		}
		filterChain.doFilter(request, response);
	  }
	}