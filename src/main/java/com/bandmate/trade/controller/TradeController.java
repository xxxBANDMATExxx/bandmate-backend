package com.bandmate.trade.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.bandmate.common.response.ApiResponse;
import com.bandmate.security.model.CustomUserDetails;
import com.bandmate.trade.dto.TradeRequestDTO;
import com.bandmate.trade.dto.TradeResponseDTO;
import com.bandmate.trade.service.TradeService;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api")
public class TradeController {

	private final TradeService tradeService;
	
//	// 중고악기 게시글 조회
//	@GetMapping("/trade")
//	public ResponseEntity<ApiResponse<List<TradeResponseDTO>>> getTradePost(
//			@AuthenticationPrincipal CustomUserDetails userDetails,
//			HttpServletRequest request
//			){
//		
//	}
	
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
}
