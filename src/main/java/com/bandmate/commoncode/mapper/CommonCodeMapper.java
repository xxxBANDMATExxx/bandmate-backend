package com.bandmate.commoncode.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.bandmate.commoncode.entity.COMTNCD;
import com.bandmate.commoncode.entity.GroupCode;

/**
 * 공통코드 매퍼 인터페이스
 */
@Mapper
public interface CommonCodeMapper {

    /**
     * 모든 공통코드 조회
     */
    List<COMTNCD> selectAllCommonCodes();


    /**
     * ✅ 특정 공통코드 조회 (코드로 검색)
     * @param code 공통코드 (예: "gender_01", "position_02")
     * @return 공통코드 엔티티
     */
    COMTNCD selectCommonCodeByCode(@Param("code") String code);

    
    /**
     * 그룹코드로 공통코드 조회
     * @param groupCodeList
     * @return List<GroupCode> 공통코드 리스트
     */
    List<GroupCode> getCommonCodesByGroupCode(List<String> groupCodeList);
    
    /**
     * 공통코드 이름 조회
     * @param code 공통코드 (예: "gender_01", "age_02", "1100")
     * @return 코드 이름 (예: "남성", "20대", "서울")
     */
    String getCodeName(@Param("code") String code);

}