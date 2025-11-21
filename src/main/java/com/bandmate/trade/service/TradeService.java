package com.bandmate.trade.service;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.cors.CorsConfigurationSource;

import com.bandmate.exception.CustomException;
import com.bandmate.exception.ErrorCode;
import com.bandmate.trade.dto.InstrumentEquipmentsDTO;
import com.bandmate.trade.dto.InstrumentHierarchyDTO;
import com.bandmate.trade.dto.TradePostDTO;
import com.bandmate.trade.dto.TradeResponseDTO;
import com.bandmate.trade.entity.Trade;
import com.bandmate.trade.mapper.TradeMapper;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Transactional
@Service
public class TradeService {

	private final TradeMapper trademapper;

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
				trade.getInstEquipmentId(),
				trade.getImages()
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
	
	
	
	
}