package com.bandmate.file.mapper;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Mapper;

import com.bandmate.file.entity.ComtnFile;
import com.bandmate.file.entity.ComtnFileRel;

@Mapper
public interface FileMapper {

	// 단일 파일 정보 저장
	int insertFile(ComtnFile comtnFile);
	
	// 파일 관계 저장
	int insertFileRelation(ComtnFileRel comtnFileRel);
	
	// 특정 대상의 모든 파일 번호 조회
	List<String> selectFileNosByTarget(String targetTypeId, String tblNm);
	
	// 파일 조회
	ComtnFile selectFileById(String fileIdx);
	
	// 파일 관계 삭제
	int deleteFileRelById(String fileIdx);
	
	// 파일 정보 삭제
	int deleteFileById(String fileIdx);
	
	// 파일 임시저장 -> 저장 업데이트
	int updateTempFilesToPost(Map<String, Object> params);
	
	// 오래된 임시저장 파일 스케쥴링
	List<ComtnFile> selectOldTempFiles();
}
