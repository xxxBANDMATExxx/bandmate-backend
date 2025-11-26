package com.bandmate.studio.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;

import com.bandmate.studio.dto.studioPost.StudioPostResponseDTO;
import com.bandmate.studio.dto.studioPost.StudioPostsRequestDTO;
import com.bandmate.studio.dto.studioPost.StudioPostsResponseDTO;
import com.bandmate.studio.entity.CommonBoard;
import com.bandmate.studio.entity.StudioBoard;

@Mapper
public interface StudioPostMapper {
    
    /**
     * COMTNBBS 게시글 등록
     */
    int writePost(CommonBoard commonBoard);
    
    /**
     * STUDIOBBS 등록
     */
    int writeStudioBbs(StudioBoard studioBoard);
    
    /**
     * 스튜디오 게시글 목록 조회
     */
    List<StudioPostsResponseDTO> getStudioPosts(StudioPostsRequestDTO requestDTO);
    
    /**
     * 게시글 상세 정보 조회
     */
    StudioPostResponseDTO getStudioPostDetail(Long postNo);
    
}