package com.bandmate.performance.controller;

import org.springframework.web.bind.annotation.*;
import com.bandmate.performance.dto.EventBBSWriteRequestDTO;
import com.bandmate.performance.service.PerformanceService;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/performance")
@RequiredArgsConstructor
public class PerformanceController {

    private final PerformanceService performanceService;

    @PostMapping("/write")
    public String writePerformance(@RequestBody EventBBSWriteRequestDTO requestDTO) {
        performanceService.writePerformance(requestDTO);
        return "공연 안내글 등록 완료!";
    }
}
