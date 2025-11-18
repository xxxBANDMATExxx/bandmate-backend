package com.bandmate.commoncode.mapper;

import com.bandmate.commoncode.entity.ComtnBbs;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface ComtnBbsMapper {

    /**
     * 게시글 등록
     */
    void insertComtnBbs(ComtnBbs comtnBbs);

    /**
     * 게시글 조회
     */
    ComtnBbs selectComtnBbsById(@Param("postNo") Long postNo);

    /**
     * 게시글 수정
     */
    void updateComtnBbs(ComtnBbs comtnBbs);

    /**
     * 게시글 삭제
     */
    void deleteComtnBbs(@Param("postNo") Long postNo);
}