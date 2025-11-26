package com.bandmate.studio.dto.studioPost;

import java.util.List;

import lombok.Data;

/**
 * 스튜디오 게시글 목록 조회 요청 DTO
 * 
 * GET /api/studio/post/list
 * 
 * 쿼리스트링 예시:
 * ?searchType=all&keyword=test&type=studio_post_type_01&region=1100,2600
 */
@Data
public class StudioPostsRequestDTO {
    
    /**
     * 검색 타입
     * - "all": 전체 (제목 + 내용 + 작성자)
     * - "title": 제목
     * - "writer": 작성자
     */
    private String searchType;
    private String keyword;
    
    private String type;
    private String region;
    private List<String> regionList;
    
}