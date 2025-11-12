package com.bandmate.common.service;

import com.bandmate.exception.CustomException;
import com.bandmate.exception.ErrorCode;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import com.bandmate.common.entity.ComtnFile;
import com.bandmate.common.entity.ComtnFileRel;
import com.bandmate.common.mapper.FileMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Slf4j
@RequiredArgsConstructor
@Transactional
@Service
public class FileService {

	@Value("${file.upload.path}")
	private String uploadPath;

	private final FileMapper fileMapper;

	/**
	 * 여러 파일 저장
	 * 
	 * @param files     업로드된 파일들
	 * @param targetId  대상 ID (예: roomSn)
	 * @param tableName 테이블명 (예: "STUDIOROOM")
	 * @param typeCode  타입 코드 (예: "ROOM_IMG")
	 * @return 저장된 파일 번호 리스트
	 */
	public List<Long> saveFiles(List<MultipartFile> files, String targetId, String tableName, String typeCode) {
		List<Long> fileNos = new ArrayList<>();

		if (files == null || files.isEmpty()) {
			return fileNos;
		}

		for (MultipartFile file : files) {
			if (!file.isEmpty()) {
				Long fileNo = saveFile(file, targetId, tableName, typeCode);
				fileNos.add(fileNo);
			}
		}

		return fileNos;
	}

	/**
	 * 단일 파일 저장
	 */
	private Long saveFile(MultipartFile file, String targetId, String tableName, String typeCode) {
		try {
			// 1. 파일 정보 생성
			String originalFileName = file.getOriginalFilename();
			String storageFileName = generateStorageFileName(originalFileName);
			String datePath = generateDatePath(); // 날짜별 폴더 (2024/11/13)

			// 2. 저장 경로 생성
			String fullPath = uploadPath + datePath;
			File directory = new File(fullPath);
			if (!directory.exists()) {
				directory.mkdirs(); // 폴더 생성
			}

			// 3. 파일 물리적 저장
			Path filePath = Paths.get(fullPath, storageFileName);
			Files.write(filePath, file.getBytes());

			// 4. DB에 파일 정보 저장 (COMTNFILE)
			ComtnFile comtnFile = new ComtnFile();
			comtnFile.setOriginalFileName(originalFileName);
			comtnFile.setStorageFileName(storageFileName);
			comtnFile.setFilePath(datePath); // 상대 경로만 저장
			comtnFile.setFileSize(file.getSize());
			comtnFile.setFileRegistrationDate(LocalDate.now());

            int count = fileMapper.insertFile(comtnFile); // useGeneratedKeys로 fileNo 자동 세팅
            if(count > 0) log.info("방 등록 수 : {}", count);

			Long fileNo = comtnFile.getFileNo();
			if (fileNo == null) {
				throw new CustomException(ErrorCode.FILE_UPLOAD_ERROR);
			}

			// 5. 파일 관계 저장 (COMTNFILEREL)
			ComtnFileRel fileRel = new ComtnFileRel();
			fileRel.setTargetTypeId(targetId);
			fileRel.setFileNo(fileNo);
			fileRel.setTableName(tableName);
			fileRel.setTypeCode(typeCode);

			count = fileMapper.insertFileRelation(fileRel);
            if(count > 0) log.info("방 등록 수 : {}", count);

			return fileNo;

		} catch (IOException e) {
			throw new CustomException(ErrorCode.FILE_UPLOAD_ERROR);
		}
	}

	/**
	 * 저장용 파일명 생성 (UUID + 확장자)
	 */
	private String generateStorageFileName(String originalFileName) {
		String extension = "";
		if (originalFileName != null && originalFileName.contains(".")) {
			extension = originalFileName.substring(originalFileName.lastIndexOf("."));
		}
		return UUID.randomUUID().toString() + extension;
	}

	/**
	 * 날짜별 경로 생성 (2024/11/13)
	 */
	private String generateDatePath() {
		return LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd")) + "/";
	}
}