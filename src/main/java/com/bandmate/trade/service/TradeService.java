package com.bandmate.trade.service;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.bandmate.exception.CustomException;
import com.bandmate.exception.ErrorCode;
import com.bandmate.file.entity.ComtnFile;
import com.bandmate.file.entity.ComtnFileRel;
import com.bandmate.file.mapper.FileMapper;
import com.bandmate.file.util.FilesUtils;
import com.bandmate.trade.dto.InstrumentHierarchyDTO;
import com.bandmate.trade.dto.TradePostDTO;
import com.bandmate.trade.dto.TradeRequestDTO;
import com.bandmate.trade.dto.TradeResponseDTO;
import com.bandmate.trade.entity.Trade;
import com.bandmate.trade.mapper.TradeMapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
@Transactional
@Service
public class TradeService {

	private final TradeMapper trademapper;
	private final FileMapper fileMapper;
	private final FilesUtils filesUtils;
	
	// 중고악기 게시글 상세 조회
	public TradeResponseDTO getTradebyId(Long tradeNO, Long memberId) {
		Trade trade = trademapper.getTradeInfoById(tradeNO);
		if(trade == null) {
			throw new CustomException(ErrorCode.TRADE_POST_NOT_FOUND);
		}
		return new TradeResponseDTO(
				trade.getTradeNO(),
				trade.getModelName(),
				trade.getDealTypeCode(),
				trade.getDealAreaCode(),
				trade.getDealHopePrice(),
				trade.getInstEquipmentId()
		);
	}
	// 중고악기 게시글 리스트 조회
	public List<TradePostDTO> getTrades(Long memberId) {
	    List<Trade> tradePosts = trademapper.getTradesByMbrId(memberId);

	    if(tradePosts == null || tradePosts.isEmpty()) {
	        return Collections.emptyList();
	    }

	    return tradePosts.stream()
	            .map(TradePostDTO::from)  // ⭐ 간결!
	            .collect(Collectors.toList());
	}
	
	// 중고거래 악기 계층 api 조회
	public List<InstrumentHierarchyDTO> getInstClassify(List<String> instequipList){
		
		List<InstrumentHierarchyDTO> hierarchyList = trademapper.selectInstrumentEquipmentsHierarchy();
		
		return hierarchyList;
	}
	
	// 에디터 이미지 임시저장 케러셀 이미지는 게시글 등록하는 시점 등록
	public ComtnFile uploadTempEditorImage(MultipartFile multipartFile, String memberEmail) {
		
		ComtnFile uploadFileInfo = filesUtils.uploadFile(multipartFile);
		fileMapper.insertFile(uploadFileInfo);
		
		ComtnFileRel fileRel = new ComtnFileRel();
		fileRel.setFileIdx(uploadFileInfo.getfileIdx());
		fileRel.setTableName("TRADEBBS");
		fileRel.setTargetTypeId(memberEmail);
		fileRel.setTypeCode("TEMP");
		
		fileMapper.insertFileRelation(fileRel);
		
		return uploadFileInfo;
	}
	
	// 중고거래 게시글 작성
	public TradeResponseDTO writeTradePost(TradeRequestDTO requestDTO,Long mbrId,List<ComtnFile> uploadFileList){
		requestDTO.setMemberId(mbrId);
		trademapper.insertComtnBbs(requestDTO);
		trademapper.insertTradePost(requestDTO);
		var targetId = String.valueOf(requestDTO.getMemberEmail());
		var WriterId = requestDTO.getMemberId();
		if(uploadFileList != null && !uploadFileList.isEmpty()) {
			for(ComtnFile comtnFile : uploadFileList ) {
				
				fileMapper.insertFile(comtnFile);
				log.info("ㄱ. 파일 테이블 저장 완료: fileIdx={}", comtnFile.getfileIdx());
				var fileIdx = comtnFile.getfileIdx();
				
				ComtnFileRel fileRel = new ComtnFileRel();
				fileRel.setFileIdx(fileIdx);
				fileRel.setTableName("temp");
				fileRel.setTargetTypeId(targetId);
				fileRel.setTypeCode("COMMON");
				
				fileMapper.insertFileRelation(fileRel);
				log.info("ㄴ. 관계 테이블 저장 완료: targetId={}", targetId);
			}
		}	return TradeResponseDTO.from(requestDTO);
	}
}