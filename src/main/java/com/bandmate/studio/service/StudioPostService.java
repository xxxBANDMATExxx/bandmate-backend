package com.bandmate.studio.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bandmate.studio.dto.StudioPostCreateRequestDTO;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Transactional
@Slf4j
@RequiredArgsConstructor
@Service
public class StudioPostService {

	
	public Long writeStudioPost(StudioPostCreateRequestDTO requestDTO, Long memberId) {
		
		
		return 1L;
	}
	
	
}
