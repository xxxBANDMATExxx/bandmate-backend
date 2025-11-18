package com.bandmate.security.provider;

import java.util.ArrayList;
import java.util.List;

import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.bandmate.security.model.CustomUserDetails;
import com.bandmate.security.service.CustomUserDetailsService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
@RequiredArgsConstructor
public class CustomAuthenticationProvider implements AuthenticationProvider{

	private final CustomUserDetailsService customUserDetailsService; 
	private final PasswordEncoder passwordEncoder;
	
	@Override
	public Authentication authenticate(Authentication authentication) throws AuthenticationException {
		
		String memberEmail = authentication.getName();
        String memberPassword = authentication.getCredentials().toString();
        var authenticationContext = customUserDetailsService.loadUserByUsername(memberEmail);
        
        if (authenticationContext != null) {
        	
        	
            if(passwordEncoder.matches(memberPassword, authenticationContext.getPassword())) {
                List<GrantedAuthority> authorities = new ArrayList<>();
                		authorities.add(new SimpleGrantedAuthority("ROLE_USER"));
                return new UsernamePasswordAuthenticationToken(authenticationContext, memberPassword, authenticationContext.getAuthorities());
            } else {
                throw new BadCredentialsException("Invalid password");
            }
        } else {
            throw new BadCredentialsException("No user registered with this details");
        }
	}
	
	@Override
	public boolean supports(Class<?> authentication) {
	
		return (UsernamePasswordAuthenticationToken.class.isAssignableFrom(authentication));
	}
}
