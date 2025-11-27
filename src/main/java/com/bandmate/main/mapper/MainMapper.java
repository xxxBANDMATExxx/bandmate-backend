package com.bandmate.main.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import com.bandmate.main.dto.*;

@Mapper
public interface MainMapper {
    
    /**
     * 인기 밴드 모집글 조회 (조회수 TOP 3)
     */
    List<MainPopularPostDTO> getPopularBandPosts();
    
    /**
     * 최신 게스트 모집글 조회 (최신순 3개)
     */
    List<MainPopularPostDTO> getRecentGuestPosts();
    
    /**
     * 합주실 게시글 최신 5개
     */
    List<MainStudioDTO> getRecentStudioPosts();
    
    /**
     * 공연안내 게시글 최신 5개
     */
    List<MainPerformanceDTO> getRecentPerformancePosts();
    
    /**
     * 중고악기 게시글 최신 5개
     */
    List<MainTradeDTO> getRecentTradePosts();
}