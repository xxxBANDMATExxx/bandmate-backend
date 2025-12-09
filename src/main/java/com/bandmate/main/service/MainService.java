package com.bandmate.main.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bandmate.main.dto.*;
import com.bandmate.main.mapper.MainMapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 메인 페이지 서비스
 */
@Slf4j
@Transactional(readOnly = true)
@RequiredArgsConstructor
@Service
public class MainService {

    private final MainMapper mainMapper;

    /**
     * 메인 페이지 전체 데이터 조회
     */
    public MainPageResponseDTO getMainPageData() {
        log.info("메인 페이지 데이터 조회 시작");

        // 1. 인기 게시글 (밴드 3개 + 게스트 3개)
        List<MainPopularPostDTO> popularBand = mainMapper.getPopularBandPosts();
        List<MainPopularPostDTO> popularGuest = mainMapper.getRecentGuestPosts();
        
        List<MainPopularPostDTO> popular = new ArrayList<>();
        popular.addAll(popularBand);
        popular.addAll(popularGuest);

        // 2. 합주실 최신 5개
        List<MainStudioDTO> studio = mainMapper.getRecentStudioPosts();

        // 3. 공연안내 최신 5개
        List<MainPerformanceDTO> performance = mainMapper.getRecentPerformancePosts();

        // 4. 중고악기 최신 5개
        List<MainTradeDTO> trade = mainMapper.getRecentTradePosts();

        log.info("메인 페이지 데이터 조회 완료 - 인기글: {}, 합주실: {}, 공연: {}, 중고: {}", 
                 popular.size(), studio.size(), performance.size(), trade.size());

        return MainPageResponseDTO.builder()
                .popular(popular)
                .studio(studio)
                .performance(performance)
                .trade(trade)
                .build();
    }
}