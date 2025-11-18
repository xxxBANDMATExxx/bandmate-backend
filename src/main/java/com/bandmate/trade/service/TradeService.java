package com.bandmate.trade.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bandmate.exception.CustomException;
import com.bandmate.exception.ErrorCode;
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
				trade.getInstEquipmentId()
		);
	}
}