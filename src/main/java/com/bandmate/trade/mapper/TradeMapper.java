package com.bandmate.trade.mapper;

import org.apache.ibatis.annotations.Mapper;

import com.bandmate.trade.entity.Trade;

@Mapper
public interface TradeMapper {
	
	Trade getTradeInfoById(Long tradeNO);
}
