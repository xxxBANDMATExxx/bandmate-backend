package com.bandmate.performance.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.bandmate.performance.dto.EventBBSWriteRequestDTO;
import com.bandmate.performance.mapper.PerformanceMapper;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PerformanceService {

    private final PerformanceMapper performanceMapper;

    // 공연 글 등록
    @Transactional
    public void writePerformance(EventBBSWriteRequestDTO dto) {

    	 System.out.println("DTO: " + dto);
    	 
        if(dto.getPostNo() == null) {
            performanceMapper.insertComtnBbs(dto); // insert 후 dto.postNo 채워짐
        }
        Long postNo = dto.getPostNo();

        Map<String, Object> eventMap = new HashMap<>();
        eventMap.put("eventPlcAddr", dto.getEventPlcAddr());
        eventMap.put("eventPlcAddrDetail", dto.getEventPlcAddrDetail());
        eventMap.put("eventBgngDt", dto.getEventBgngDt());
        eventMap.put("eventEndDt", dto.getEventEndDt());
        eventMap.put("eventFeeAmt", dto.getEventFeeAmt());
        eventMap.put("eventLinkUrl", dto.getEventLinkUrl());
        eventMap.put("postNo", postNo);

        performanceMapper.insertEventBbs(eventMap);

        Object eventPostNoObj = eventMap.get("eventPostNo");
        Long eventPostNo = null;
        if(eventPostNoObj instanceof Number){
            eventPostNo = ((Number) eventPostNoObj).longValue();
        }

        performanceMapper.insertEventGenre(Map.of(
            "eventPostNo", eventPostNo,
            "genreCd", dto.getGenreCd()
        ));
    }

    // 공연 글 수정
    @Transactional
    public void updatePerformance(EventBBSWriteRequestDTO dto) {
        Long eventPostNo = dto.getEventPostNo();

        Map<String, Object> eventMap = new HashMap<>();
        eventMap.put("eventPostNo", eventPostNo);
        eventMap.put("eventPlcAddr", dto.getEventPlcAddr());
        eventMap.put("eventPlcAddrDetail", dto.getEventPlcAddrDetail());
        eventMap.put("eventBgngDt", dto.getEventBgngDt());
        eventMap.put("eventEndDt", dto.getEventEndDt());
        eventMap.put("eventFeeAmt", dto.getEventFeeAmt());
        eventMap.put("eventLinkUrl", dto.getEventLinkUrl());

        performanceMapper.updateEventBbs(eventMap);

        performanceMapper.updateEventGenre(Map.of(
            "eventPostNo", eventPostNo,
            "genreCd", dto.getGenreCd()
        ));
    }

    // 공연 글 조회
    public EventBBSWriteRequestDTO getPerformance(Long eventPostNo) {
        EventBBSWriteRequestDTO dto = performanceMapper.selectEventBbs(eventPostNo);

        String genreCd = performanceMapper.selectEventGenre(eventPostNo);
        dto.setGenreCd(genreCd);

        return dto;
    }

    // 공연 리스트 조회
    public List<EventBBSWriteRequestDTO> listPerformances(String genreCd, String startDate, String endDate) {
        Map<String, Object> paramMap = new HashMap<>();
        paramMap.put("genreCd", genreCd);
        if(startDate != null && endDate != null) {
            paramMap.put("startDate", startDate + " 00:00:00");
            paramMap.put("endDate", endDate + " 23:59:59");
        }
        return performanceMapper.selectEventList(paramMap);
    }
    
    @Transactional
    public void deletePerformance(Long eventPostNo) {

        // 1. 장르 삭제
        performanceMapper.deleteEventGenre(eventPostNo);



        // 3. EVENTBBS 삭제
        performanceMapper.deleteEventBbs(eventPostNo);

        // 4. COMTNBBS 삭제 (게시글 원본)
        performanceMapper.deleteComtnBbs(eventPostNo);
    }

}
