package com.bandmate.trade.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;

import com.bandmate.trade.dto.InstrumentEquipmentsDTO;
import com.bandmate.trade.dto.InstrumentHierarchyDTO;
import com.bandmate.trade.entity.Trade;

@Mapper
public interface TradeMapper {
	
	// 게시글 상세 조회
	Trade getTradeInfoById(Long tradeNO);
	// 게시글 리스트 조회
	List<Trade> getTradesByMbrId(Long memberId);
	
	//List<InstrumentEquipmentsDTO> selectInstrumentEquipments();
	
	List<InstrumentHierarchyDTO> selectInstrumentEquipmentsHierarchy();
	
}
