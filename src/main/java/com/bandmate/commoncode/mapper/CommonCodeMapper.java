package com.bandmate.commoncode.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;

import com.bandmate.commoncode.entity.COMTNCD;
import com.bandmate.commoncode.entity.GroupCode;

/**
 * 공통코드 매퍼 인터페이스
 */
@Mapper
public interface CommonCodeMapper {
    
    /**
     * 사용 중인 모든 공통코드 조회
     * @return 공통코드 리스트
     */
    List<COMTNCD> selectAllCommonCodes();
    
    /**
     * 그룹코드로 공통코드 조회
     * @param groupCodeList
     * @return List<GroupCode> 공통코드 리스트
     */
    List<GroupCode> getCommonCodesByGroupCode(List<String> groupCodeList);
}