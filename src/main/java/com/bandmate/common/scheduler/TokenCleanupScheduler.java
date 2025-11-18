package com.bandmate.common.scheduler;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.bandmate.auth.mapper.AuthMapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class TokenCleanupScheduler {

	private final AuthMapper authMapper;
	
	@Scheduled(cron ="0 0 4 * * *")
	@Transactional
	public void cleanupExpiredTokens() {
		log.info("만료된 블랙리스트 토큰 삭제 작업 시작");
		authMapper.deleteExpiredBlackList();
		log.info("만료된 블랙리스트 토큰 삭제 완료.");
	}
}
