package com.bandmate.trade.service;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.bandmate.exception.CustomException;
import com.bandmate.exception.ErrorCode;
import com.bandmate.file.entity.ComtnFile;
import com.bandmate.file.entity.ComtnFileRel;
import com.bandmate.file.mapper.FileMapper;
import com.bandmate.file.service.FileService;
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

	private final TradeMapper tradeMapper;
	private final FileMapper fileMapper;
	private final FilesUtils filesUtils;
	private final FileService fileService;
	
	// 중고악기 게시글 상세 조회
	public TradeResponseDTO getTradebyId( Long tradeNO , Long mbrId) {
		Trade trade = tradeMapper.getTradeInfoById(tradeNO);
		
		if(trade == null) throw new CustomException(ErrorCode.TRADE_POST_NOT_FOUND);
			
		return TradeResponseDTO.builder()
							   .tradeNo(trade.getTradeNo())
							   .postNO(trade.getPostNO())
							   .instEquipmentId(trade.getInstEquipmentId())
							   .dealHopePrice(trade.getDealHopePrice())
							   .dealAreaCode(trade.getDealAreaCode())
							   .dealAreaName(trade.getDealAreaName())
							   .dealTypeCode(trade.getDealTypeCode())
							   .dealTypeName(trade.getDealTypeName())
							   .modelName(trade.getModelName())
							   .bbsTitle(trade.getBbsTitle())
							   .postContent(trade.getPostContent())
							   .mbrId(trade.getMbrId())
							   .memberEmail(trade.getMemberEmail())
							   .creationDate(trade.getCreationDate())
							   .instEquipClsfName(trade.getInstEquipClsfName())
							   .writerNickname(trade.getWriterNickname())
							   .imageFileInfo(trade.getImageFileInfo())
							   .build();
	}
	// 중고악기 게시글 리스트 조회
	public List<TradePostDTO> getTrades(Long memberId) {
	    List<TradePostDTO> tradePosts = tradeMapper.getTradesByMbrId(memberId);

	    if(tradePosts == null || tradePosts.isEmpty()) {
	        return Collections.emptyList();
	    }

	    return tradePosts;
	}
	
	// 중고거래 악기 계층 api 조회
	public List<InstrumentHierarchyDTO> getInstClassify(List<String> instequipList){
		
		List<InstrumentHierarchyDTO> hierarchyList = tradeMapper.selectInstrumentEquipmentsHierarchy();
		
		return hierarchyList;
	}
	
	// 에디터 이미지 임시저장 케러셀 이미지는 게시글 등록하는 시점 등록
	public ComtnFile uploadTempEditorImage(MultipartFile multipartFile, String memberEmail) {
		
		ComtnFile uploadFileInfo = filesUtils.uploadFile(multipartFile);
		fileMapper.insertFile(uploadFileInfo);
		
		ComtnFileRel fileRel = new ComtnFileRel();
		fileRel.setFileIdx(uploadFileInfo.getfileIdx());
		fileRel.setTableName("TEMP");
		fileRel.setTargetTypeId(memberEmail);
		fileRel.setTypeCode("EDITOR");
		
		fileMapper.insertFileRelation(fileRel);
		
		return uploadFileInfo;
	}
	
	// 중고거래 게시글 작성

	public TradeResponseDTO writeTradePost(TradeRequestDTO requestDTO,Long mbrId,List<ComtnFile> uploadFileList){
		requestDTO.setMemberId(mbrId);
		tradeMapper.insertComtnBbs(requestDTO);
		tradeMapper.insertTradePost(requestDTO);

		var postNO = String.valueOf(requestDTO.getPostNO());
		var memberEmail = requestDTO.getMemberEmail();
		var WriterId = requestDTO.getMemberId();

		if(uploadFileList != null && !uploadFileList.isEmpty()) {
			for(ComtnFile comtnFile : uploadFileList ) {
				fileMapper.insertFile(comtnFile);
				log.info("파일 테이블 저장: fileIdx={} <<<<<<<<", comtnFile.getfileIdx());
				var fileIdx = comtnFile.getfileIdx();

				ComtnFileRel fileRel = new ComtnFileRel();
				fileRel.setFileIdx(comtnFile.getfileIdx());
				fileRel.setTableName("TRADEBBS");
				fileRel.setTargetTypeId(postNO);
				fileRel.setTypeCode("CAROUSEL");
				fileMapper.insertFileRelation(fileRel);
				log.info("관계 테이블 저장: targetId={} <<<<<<<<21332", postNO);
			}
		} 	// (이메일) -> 게시글번호 에디터이미지 소유권 변경
		Map<String, Object> updateParams = new HashMap<>();
			updateParams.put("postNO", postNO);
			updateParams.put("memberEmail", memberEmail);
			updateParams.put("TEMP", "TRADEBBS");
			fileMapper.updateTempFilesToPost(updateParams);

			return TradeResponseDTO.from(requestDTO);
	}
	
	// 중고거래 게시글 삭제
	public TradeResponseDTO deletePost(Long mbrId, Long tradeNO) {
		Trade trade = tradeMapper.getTradeInfoById(tradeNO);
		if(trade == null) {
			throw new CustomException(ErrorCode.TRADE_POST_NOT_FOUND);
		}
		Long postNO = trade.getPostNO();
		fileService.deleteFilesByTarget(String.valueOf(postNO), "TRADEBBS");
		
		int deleteTradePostCount = tradeMapper.deleteTradePost(tradeNO);
		
		if(deleteTradePostCount > 0) {
			tradeMapper.deleteComtnBbs(postNO);
		} else {
			throw new CustomException(ErrorCode.POST_NOT_FOUND);
		}
		return null;
	}
		
	// 중고거래 게시글 수정
	public TradeResponseDTO EditTrade(TradeRequestDTO requestDTO, Long tradeNO,Long mbrId,List<ComtnFile> uploadFileList) {
		
		Trade trade = tradeMapper.getTradeInfoById(tradeNO);
		if(trade == null) throw new CustomException(ErrorCode.TRADE_POST_NOT_FOUND);
		if(!trade.getMbrId().equals(mbrId)) throw new CustomException(ErrorCode.UNAUTHORIZED);
		
		requestDTO.setTradeNo(tradeNO);
		requestDTO.setPostNO(trade.getPostNO());
		requestDTO.setMemberId(mbrId);
		
		tradeMapper.updateTradePost(requestDTO);
		tradeMapper.updateComtnBbs(requestDTO);
		
		String postNOstr = String.valueOf(trade.getPostNO());
		
		fileService.deleteFilesByTarget(postNOstr, "TRADEBBS");
		
		if(uploadFileList != null && !uploadFileList.isEmpty()) {
			for(ComtnFile comtnFile : uploadFileList) {
				fileMapper.insertFile(comtnFile);
				log.info("게시글 수정 파일 등록테스트 {} <<<" , comtnFile.getfileIdx());
				
				ComtnFileRel fileRel = new ComtnFileRel();
				fileRel.setFileIdx(comtnFile.getfileIdx());
				fileRel.setTableName("TRADEBBS");
				fileRel.setTypeCode("CAROUSEL");
				fileRel.setTargetTypeId(postNOstr);
				fileMapper.insertFileRelation(fileRel);
				log.info("게시글 수정 파일관계 등록테스트 {} <<<" , postNOstr);
			}
		}
			Map<String , Object> updateParams = new HashMap<>();
				updateParams.put("postNO",postNOstr);
				updateParams.put("memberEmail", trade.getMemberEmail());
				updateParams.put("TEMP", "TRADEBBS");
				
		fileMapper.updateTempFilesToPost(updateParams); 
			
		return TradeResponseDTO.from(requestDTO);
	}
}