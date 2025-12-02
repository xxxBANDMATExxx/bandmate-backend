package com.bandmate.file.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import com.bandmate.exception.CustomException;
import com.bandmate.exception.ErrorCode;
import com.bandmate.file.dto.FileResponseDTO;
import com.bandmate.file.entity.ComtnFile;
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
	
	@Value("${file.upload.path}")
	private String fileRealPath;
	
	@Value("${file.upload.driver}")
	private String fileRealDriver;

	/**
	 * 단일 파일 저장
	 * @return 생성된 fileIdx
	 */
	public String saveFiles(MultipartFile multipartFile, String targetId, String tableName, String typeCode) {
		var comtnFile = filesUtils.uploadFile(multipartFile);
		fileMapper.insertFile(comtnFile);
		String fileIdx = comtnFile.getfileIdx();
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
	        	
	        	String fileIdx = comtnFile.getfileIdx();
	    		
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
	
	/**
	 * 다중 파일 저장
	 * @return 생성된 file객체 리스트
	 */	
	public List<ComtnFile> saveFiles(List<MultipartFile> multipartFiles, Long targetId, String tableName, String typeCode) {
	    List<ComtnFile> fileList = new ArrayList<>();
	    
	    if (multipartFiles == null || multipartFiles.isEmpty()) {
	        return fileList;  // 빈 리스트 반환
	    }
	    
	    for (MultipartFile file : multipartFiles) {
	        if (!file.isEmpty()) {
	        	var comtnFile = filesUtils.uploadFile(file);
	        	fileMapper.insertFile(comtnFile);
	        	
	        	String fileIdx = comtnFile.getfileIdx();
	    		String convertTargetId = Long.toString(targetId);
	        	
	    		ComtnFileRel fileRel = new ComtnFileRel();
	    		fileRel.setTargetTypeId(convertTargetId);
	    		fileRel.setFileIdx(fileIdx);
	    		fileRel.setTableName(tableName);
	    		fileRel.setTypeCode(typeCode);
	    		
	    		fileMapper.insertFileRelation(fileRel);
	    		
	    		fileList.add(comtnFile);
	        }
	    }
	    
	    return fileList;
	}
	
	/**
	 * 특정 대상의 모든 파일 삭제
	 * @param targetTypeId 대상 ID (예: roomSn)
	 * @param tblNm 테이블명 (예: "STUDIOROOM")
	 */
	public void deleteFilesByTarget(String targetTypeId, String tblNm) {
	    try {
	        // 1. 파일 관계 조회
	        List<String> fileNos = fileMapper.selectFileNosByTarget(targetTypeId, tblNm);
	        
	        if (fileNos == null || fileNos.isEmpty()) {
	            log.info("삭제할 파일 없음 - targetTypeId: {}, tblNm: {}", targetTypeId, tblNm);
	            return;
	        }
	        
	        // 2. 각 파일 삭제
	        for (String fileIdx : fileNos) {
	            // 2-1. 파일 정보 조회
	            ComtnFile fileInfo = fileMapper.selectFileById(fileIdx);
	            
	            if (fileInfo != null) {
	                // 2-2. 실제 파일 삭제
	                deletePhysicalFile(fileInfo.getFilePath());
	                
	                // 2-3. 파일 관계 삭제
	                fileMapper.deleteFileRelById(fileIdx);
	                
	                // 2-4. 파일 정보 삭제
	                fileMapper.deleteFileById(fileIdx);
	                
	                log.info("파일 삭제 완료 - fileNo: {}, path: {}", fileIdx, fileInfo.getFilePath());
	            }
	        }
	        
	        log.info("대상의 모든 파일 삭제 완료 - targetTypeId: {}, tblNm: {}, 삭제 파일 수: {}", 
	                 targetTypeId, tblNm, fileNos.size());
	        
	    } catch (Exception e) {
	        log.error("파일 삭제 실패 - targetTypeId: {}, tblNm: {}, error: {}", 
	                  targetTypeId, tblNm, e.getMessage());
	        throw new RuntimeException("파일 삭제 중 오류 발생", e);
	    }
	}

	/**
	 * 특정 파일 삭제
	 * @param 파일 IDX
	 */
	public void deleteFileById(String fileIdx) {
	    try {
	        // 1. 파일 조회
	    	ComtnFile targetFile = fileMapper.selectFileById(fileIdx);
	        
	        if (targetFile == null) {
	            log.info("삭제할 파일 없음 - fileIdx: {}", fileIdx);
	            return;
	        }
	        
	        // 2. 파일 삭제
            if (targetFile != null) {
                // 2-2. 실제 파일 삭제
                deletePhysicalFile(targetFile.getFilePath());
                
                // 2-3. 파일 관계 삭제
                fileMapper.deleteFileRelById(fileIdx);
                
                // 2-4. 파일 정보 삭제
                fileMapper.deleteFileById(fileIdx);
                
                log.info("파일 삭제 완료 - fileNo: {}, path: {}", fileIdx, targetFile.getFilePath());
            }
	        
	    } catch (Exception e) {
	        log.error("파일 삭제 실패 - fileIdx: {}, error: {}", 
	        		fileIdx, e.getMessage());
	        throw new RuntimeException("파일 삭제 중 오류 발생", e);
	    }
	}
	
	/**
	 * 실제 파일 삭제
	 */
	private void deletePhysicalFile(String filePath) {
	    try {	    	
	    	filePath = fileRealPath + filePath;
	    	String os = System.getProperty("os.name").toLowerCase();
	    	if(StringUtils.hasLength(os) && os.contains("win")) filePath = fileRealDriver + ":" + filePath;
	        
	    	Path path = Paths.get(filePath);
	        if (Files.exists(path)) {
	            Files.delete(path);
	            log.info("물리적 파일 삭제 완료: {}", filePath);
	        } else {
	            log.warn("파일이 존재하지 않음: {}", filePath);
	        }
	    } catch (IOException e) {
	        log.error("물리적 파일 삭제 실패: {}, error: {}", filePath, e.getMessage());
	        // 물리적 파일 삭제 실패해도 DB는 삭제되도록 예외 안 던짐
	    }
	}
	
    /**
     * 특정 대상의 파일 목록 조회
     */
    public List<FileResponseDTO> getFilesByTarget(String targetTypeId, String tblNm) {
        try {
            // 1. 파일 관계에서 파일 번호 목록 조회
            List<String> fileNos = fileMapper.selectFileNosByTarget(targetTypeId, tblNm);
            
            if (fileNos == null || fileNos.isEmpty()) {
                return new ArrayList<>();
            }
            
            // 2. 각 파일 정보 조회
            List<FileResponseDTO> files = new ArrayList<>();
            for (String fileNo : fileNos) {
                ComtnFile fileInfo = fileMapper.selectFileById(fileNo);
                if (fileInfo != null) {
                    files.add(new FileResponseDTO(
                        fileInfo.getfileIdx(),
                        fileInfo.getFileOriginalName(),
                        fileInfo.getStorageFileName(),
                        fileInfo.getFilePath(),
                        fileInfo.getFileSize()
                    ));
                }
            }
            
            return files;
            
        } catch (Exception e) {
            log.error("파일 조회 실패 - targetTypeId: {}, tblNm: {}", targetTypeId, tblNm, e);
            return new ArrayList<>();
        }
    }
    
}