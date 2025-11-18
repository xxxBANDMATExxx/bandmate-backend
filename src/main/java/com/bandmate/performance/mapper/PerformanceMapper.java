package com.bandmate.performance.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;

import com.bandmate.performance.entity.EventBbs;
import com.bandmate.performance.entity.EventGenre;

@Mapper
public interface PerformanceMapper {
    
    // ========== 게시글 등록 ==========
    int insertComtnBbs(EventBbs eventBbs);
    int insertEventBbs(EventBbs eventBbs);
    int insertEventGenre(EventGenre eventGenre);
    
    // ========== 게시글 조회 ==========
    EventBbs getEventBbsById(Long eventPostNo);
    EventGenre getEventGenreById(Long eventPostNo);
    List<EventBbs> getEventBbsList(String genreCd, String startDate, String endDate);
    
    // ========== 게시글 수정 ==========
    int updateComtnBbs(EventBbs eventBbs);
    int updateEventBbs(EventBbs eventBbs);
    int updateEventGenre(EventGenre eventGenre);
    
    // ========== 게시글 삭제 ==========
    int deleteEventGenre(Long eventPostNo);
    int deleteEventBbs(Long eventPostNo);
    int deleteComtnBbs(Long postNo);
}