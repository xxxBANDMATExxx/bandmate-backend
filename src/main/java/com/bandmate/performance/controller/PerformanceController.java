package com.bandmate.performance.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.bandmate.performance.dto.EventBBSWriteRequestDTO;
import com.bandmate.performance.service.PerformanceService;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/performance")
@RequiredArgsConstructor
public class PerformanceController {

    private final PerformanceService performanceService;

    // 공연 글 작성
    @PostMapping("/write")
    public ResponseEntity<String> writePerformance(@RequestBody EventBBSWriteRequestDTO dto) {
        performanceService.writePerformance(dto);
        return ResponseEntity.ok("공연 글 작성 완료!");
    }
    
    // 공연 글 조회
    @GetMapping("/view/{eventPostNo}")
    public ResponseEntity<EventBBSWriteRequestDTO> viewPerformance(@PathVariable Long eventPostNo) {
        EventBBSWriteRequestDTO dto = performanceService.getPerformance(eventPostNo);
        return ResponseEntity.ok(dto);
    }
    
    // 공연 리스트 조회
    @GetMapping("/list")
    public ResponseEntity<List<EventBBSWriteRequestDTO>> listPerformances(
            @RequestParam(required = false) String genreCd,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {

        List<EventBBSWriteRequestDTO> list = performanceService.listPerformances(genreCd, startDate, endDate);
        return ResponseEntity.ok(list);
    }
    
 // 공연 글 수정
    @PutMapping("/update/{eventPostNo}")
    public ResponseEntity<String> updatePerformance(
            @PathVariable Long eventPostNo,
            @RequestBody EventBBSWriteRequestDTO dto) {

        dto.setEventPostNo(eventPostNo);
        performanceService.updatePerformance(dto);
        return ResponseEntity.ok("공연 글 수정 완료!");
    }



}
