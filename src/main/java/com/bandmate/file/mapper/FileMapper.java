package com.bandmate.file.mapper;

import org.apache.ibatis.annotations.Mapper;

import com.bandmate.file.entity.ComtnFile;
import com.bandmate.file.entity.ComtnFileRel;

@Mapper
public interface FileMapper {

	// 단일 파일 정보 저장
	int insertFile(ComtnFile comtnFile);
	
	// 파일 관계 저장
	int insertFileRelation(ComtnFileRel comtnFileRel);
	
}
