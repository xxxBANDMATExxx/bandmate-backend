package com.bandmate.security.model;

import java.util.Collection;

import java.util.Collections;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.bandmate.member.entity.Member;

import lombok.Getter;

@Getter
public class CustomUserDetails implements UserDetails{
	
	
	private static final long serialVersionUID = 1L;
	
	private Member memberInfo;

	public CustomUserDetails(Member memberInfo) {
		this.memberInfo = memberInfo;
	}
	
	public Member getMemberInfo() {
		return memberInfo;
	}

	@Override
	public Collection<? extends GrantedAuthority> getAuthorities() {

		String role = "ROLE_USER";
		
		return Collections.singletonList(new SimpleGrantedAuthority(role));
	}

	@Override
	public String getPassword() {
		// TODO Auto-generated method stub
		return memberInfo.getMemberPassword();
	}

	@Override
	public String getUsername() {
		// TODO Auto-generated method stub
		return memberInfo.getMemberEmail();
	}

	@Override
	public boolean isAccountNonExpired() {
		// TODO Auto-generated method stub
		return UserDetails.super.isAccountNonExpired();
	}

	@Override
	public boolean isAccountNonLocked() {
		// TODO Auto-generated method stub
		return UserDetails.super.isAccountNonLocked();
	}

	@Override
	public boolean isCredentialsNonExpired() {
		// TODO Auto-generated method stub
		return UserDetails.super.isCredentialsNonExpired();
	}

	@Override
	public boolean isEnabled() {
		// TODO Auto-generated method stub
		return UserDetails.super.isEnabled();
	}
	
	
}
