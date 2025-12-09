package com.bandmate.trade.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;

import com.bandmate.trade.dto.InstrumentHierarchyDTO;
import com.bandmate.trade.dto.TradePostDTO;
import com.bandmate.trade.dto.TradeRequestDTO;
import com.bandmate.trade.entity.Trade;

@Mapper
public interface TradeMapper {
	
	// 게시글 상세 조회
	Trade getTradeInfoById(Long tradeNO);
	// 게시글 리스트 조회
	List<TradePostDTO> getTradesByMbrId(Long memberId);
	
	//List<InstrumentEquipmentsDTO> selectInstrumentEquipments();
	
	List<InstrumentHierarchyDTO> selectInstrumentEquipmentsHierarchy();
	
	// 게시글 작성
	int insertTradePost(TradeRequestDTO requestDTO);
	// 공통게시글 작성
	int insertComtnBbs(TradeRequestDTO requestDTO);
	
	// 게시글 수정
	int updateTradePost(TradeRequestDTO requestDTO);
	// 공통게시글 수정
	int updateComtnBbs(TradeRequestDTO requestDTO);
	
	// 게시글 삭제
	int deleteTradePost(Long tradeNO);
	// 공통게시글 삭제
	int deleteComtnBbs(Long postNO);
}
