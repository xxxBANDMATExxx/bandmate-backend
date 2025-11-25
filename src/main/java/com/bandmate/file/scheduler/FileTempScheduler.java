package com.bandmate.file.scheduler;

import java.util.List;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.bandmate.file.entity.ComtnFile;
import com.bandmate.file.mapper.FileMapper;
import com.bandmate.file.service.FileService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
@Component
public class FileTempScheduler {
	
	private final FileMapper fileMapper;
	private final FileService fileService;
	
	@Scheduled(cron = "0 0 0 * * *")
	public void deleteOldTempFiles() {
		log.info("임시저장 파일 스케쥴링 시작");
		List<ComtnFile> scheduledTempFiles = fileMapper.selectOldTempFiles();
		
		if(scheduledTempFiles == null || scheduledTempFiles.isEmpty()) {
			log.info("삭제할 임시 저장 파일이 없습니다.");
			return;
		}
			
		int deleteCnt=0;
		
		for(ComtnFile scheduledTempFile : scheduledTempFiles) {
			try {
				fileService.deleteFileById(scheduledTempFile.getfileIdx());
				deleteCnt++;
			} catch (Exception e){
				log.info("파일 삭제 실패 idx{}, 에러:{}", scheduledTempFile.getfileIdx() , e.getMessage());
			}
		}
		log.info("총 삭제 임시저장 파일 {}", deleteCnt);
	}
}
