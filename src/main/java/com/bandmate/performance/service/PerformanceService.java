package com.bandmate.performance.service;

import java.util.HashMap;
import java.util.Map;
import org.springframework.stereotype.Service;
import com.bandmate.performance.dto.EventBBSWriteRequestDTO;
import com.bandmate.performance.mapper.PerformanceMapper;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PerformanceService {

    private final PerformanceMapper performanceMapper;

    public void writePerformance(EventBBSWriteRequestDTO dto) {

        // 1️⃣ COMTNBBS insert
        performanceMapper.insertComtnBbs(dto);
        Long postNo = dto.getPostNo();

        // 2️⃣ EVENTBBS insert
        Map<String, Object> eventMap = new HashMap<>();
        eventMap.put("eventPlcAddr", dto.getEventPlcAddr());
        eventMap.put("eventPlcAddrDetail", dto.getEventPlcAddrDetail());
        eventMap.put("eventBgingDt", dto.getEventBgingDt());
        eventMap.put("eventEndDt", dto.getEventEndDt());
        eventMap.put("eventFeeAmt", dto.getEventFeeAmt());
        eventMap.put("eventLinkUrl", dto.getEventLinkUrl());
        eventMap.put("postNo", postNo);

        performanceMapper.insertEventBbs(eventMap);

        // BigInteger -> Long 안전 변환
        Object eventPostNoObj = eventMap.get("eventPostNo");
        Long eventPostNo = null;
        if(eventPostNoObj instanceof Number){
            eventPostNo = ((Number) eventPostNoObj).longValue();
        }

        // 3️⃣ EVENTGENRE insert
        performanceMapper.insertEventGenre(Map.of(
            "eventPostNo", eventPostNo,
            "genreCd", dto.getGenreCd()
        ));
    }
}
