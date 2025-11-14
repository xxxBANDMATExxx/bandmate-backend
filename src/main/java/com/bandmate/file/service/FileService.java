package com.bandmate.file.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.bandmate.exception.CustomException;
import com.bandmate.exception.ErrorCode;
import com.bandmate.file.entity.ComtnFileRel;
import com.bandmate.file.mapper.FileMapper;
import com.bandmate.file.util.FilesUtils;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
@Transactional
@Service
public class FileService {

	private final FilesUtils filesUtils;
	private final FileMapper fileMapper;

	/**
	 * 단일 파일 저장
	 * @return 생성된 fileIdx
	 */
	public String saveFiles(MultipartFile multipartFile, String targetId, String tableName, String typeCode) {
		var comtnFile = filesUtils.uploadFile(multipartFile);
		fileMapper.insertFile(comtnFile);
		String fileIdx = comtnFile.getfileNo();
		if (fileIdx == null) {
		        throw new CustomException(ErrorCode.FILE_UPLOAD_ERROR);
	    }		
		
		ComtnFileRel fileRel = new ComtnFileRel();
		fileRel.setTargetTypeId(targetId);
		fileRel.setFileIdx(fileIdx);
		fileRel.setTableName(tableName);
		fileRel.setTypeCode(typeCode);
		
		fileMapper.insertFileRelation(fileRel);
		
		return fileIdx;
	}
	
	/**
	 * 다중 파일 저장
	 * @return 생성된 fileIdx 리스트
	 */	
	public List<String> saveFiles(List<MultipartFile> multipartFiles, String targetId, String tableName, String typeCode) {
	    List<String> fileIdxList = new ArrayList<>();
	    
	    if (multipartFiles == null || multipartFiles.isEmpty()) {
	        return fileIdxList;  // 빈 리스트 반환
	    }
	    
	    for (MultipartFile file : multipartFiles) {
	        if (!file.isEmpty()) {
	        	var comtnFile = filesUtils.uploadFile(file);
	        	fileMapper.insertFile(comtnFile);
	        	
	        	String fileIdx = comtnFile.getfileNo();
	    		
	    		ComtnFileRel fileRel = new ComtnFileRel();
	    		fileRel.setTargetTypeId(targetId);
	    		fileRel.setFileIdx(fileIdx);
	    		fileRel.setTableName(tableName);
	    		fileRel.setTypeCode(typeCode);
	    		
	    		fileMapper.insertFileRelation(fileRel);
	    		
	    		fileIdxList.add(fileIdx);
	        }
	    }
	    
	    return fileIdxList;
	}
	
}