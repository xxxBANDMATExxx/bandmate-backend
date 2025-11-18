package com.bandmate.auth.scheduler;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.bandmate.auth.mapper.AuthMapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@RequiredArgsConstructor
@Slf4j
public class AuthScheduler {
	
	private final AuthMapper authMapper;
	
	@Scheduled(cron = "0 0 0 * * *")
	public void removeTokenList() {
		authMapper.deleteExpiredBlackList();
		log.info("{}", "삭제완료");
		
		authMapper.deleteExpiredRefreshTokens();
		log.info("{}", "만료된 리프레시 토큰 삭제");
	}
}
