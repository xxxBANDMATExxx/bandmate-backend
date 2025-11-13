package com.bandmate.common.mapper;

import org.apache.ibatis.annotations.Mapper;

import com.bandmate.common.entity.ComtnFile;
import com.bandmate.common.entity.ComtnFileRel;

@Mapper
public interface FileMapper {

	// 파일 정보 저장
	int insertFile(ComtnFile comtnFile);
	
	// 파일 관계 저장
	int insertFileRelation(ComtnFileRel comtnFileRel);
	
}
