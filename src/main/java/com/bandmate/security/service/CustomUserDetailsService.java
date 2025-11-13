package com.bandmate.security.service;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.bandmate.member.dto.Role;
import com.bandmate.member.entity.Member;
import com.bandmate.member.mapper.MemberMapper;
import com.bandmate.security.model.CustomUserDetails;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;


@Service
@RequiredArgsConstructor
@Slf4j
public class CustomUserDetailsService implements UserDetailsService{
	
	private final MemberMapper memberMapper;
	
	// mapper getMemberInfoById(id)
	
	
	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		Member member = memberMapper.findByEmail(username)
									.orElseThrow(() -> new UsernameNotFoundException("해당 이메일을 찾을 수 없습니다:" + username));
		String memberGrade = member.getMemberGradeCode();
		Role role = Role.findByCode(memberGrade);
		
		member.setMemberGradeCode(role.name());
		
		return new CustomUserDetails(member);
	}
}
