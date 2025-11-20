package com.bandmate.trade.controller;

import java.util.ArrayList;
import java.util.List;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.bandmate.common.response.ApiResponse;
import com.bandmate.security.model.CustomUserDetails;
import com.bandmate.trade.dto.InstrumentHierarchyDTO;
import com.bandmate.trade.dto.TradePostDTO;
import com.bandmate.trade.dto.TradeRequestDTO;
import com.bandmate.trade.dto.TradeResponseDTO;
import com.bandmate.trade.service.TradeService;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
@RestController
@RequestMapping("/api")
public class TradeController {

	private final TradeService tradeService;
	
	// 중고악기 게시글 조회
	@GetMapping("/trade")
	public ResponseEntity<ApiResponse<List<TradePostDTO>>> getTradePost(
			@AuthenticationPrincipal CustomUserDetails userDetails,
			HttpServletRequest request) {
		Long mbrId = userDetails.getMemberInfo().getMemberId();
		List<TradePostDTO> trades = tradeService.getTrades(mbrId); 
		
		return ResponseEntity.ok(ApiResponse.success(trades, request.getRequestURI()));
	}
	
	// 중고악기 상세 게시글 조회
	@GetMapping("/trade/post/{tradeNO}")
	public ResponseEntity<ApiResponse<TradeResponseDTO>> getTrade(
			@PathVariable Long tradeNO,
			@AuthenticationPrincipal CustomUserDetails userDetails,
			HttpServletRequest request){
		Long mbrId = userDetails.getMemberInfo().getMemberId();
		TradeResponseDTO responseDTO = tradeService.getTradebyId(tradeNO, mbrId);
		
		return ResponseEntity.ok(ApiResponse.success(responseDTO, request.getRequestURI()));
	}
	// 게시글 작성,수정시 악기 대분류,중분류 조회 api
	@PostMapping("/instequipment")
	public ResponseEntity<?> getInstEquipmentId(
			@RequestBody(required = false) List<String> instequipList
		   ,HttpServletRequest request){
		
		List<InstrumentHierarchyDTO> instClassify = tradeService.getInstClassify(instequipList);		
//		log.info("{}<!<!<<!<!<!<!<!<!",instClassify);
		return ResponseEntity
					.ok()
					.body(ApiResponse.success(instClassify, request.getRequestURI()));
	}
//
//	// 중고악기 게시글 작성
//	@PostMapping(value = "/trade/post", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
//	public ResponseEntity<ApiResponse<TradeResponseDTO>> createTradePost(
//			@ModelAttribute TradeRequestDTO requestDTO,
//			@AuthenticationPrincipal CustomUserDetails userDetails,
//			HttpServletRequest request) {
//		Long mbrId = userDetails.getMemberInfo().getMemberId();
//		
//		TradeResponseDTO responseDTO = tradeService.writeTrade(requestDTO,mbrId);
//		
//		return ResponseEntity.status(201)
//							 .body(ApiResponse.created(responseDTO , request.getRequestURI()));
//
//		
//		
//	}

}
