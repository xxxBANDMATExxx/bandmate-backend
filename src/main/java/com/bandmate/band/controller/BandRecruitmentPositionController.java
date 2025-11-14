package com.bandmate.band.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.bandmate.band.dto.BandRecruitmentPositionRequestDTO;
import com.bandmate.band.dto.BandRecruitmentPositionResponseDTO;
import com.bandmate.band.service.BandRecruitmentPositionService;

@RestController
@RequestMapping("/api/band/recruitment/position")
public class BandRecruitmentPositionController {

    private final BandRecruitmentPositionService service;

    public BandRecruitmentPositionController(BandRecruitmentPositionService service) {
        this.service = service;
    }

    // 1️⃣ 모집포지션 추가
    @PostMapping
    public ResponseEntity<String> addPosition(@RequestBody BandRecruitmentPositionRequestDTO dto) {
        service.addPosition(dto);
        return ResponseEntity.ok("모집포지션 등록 완료!");
    }

    // 2️⃣ 모집글별 포지션 조회
    @GetMapping("/{bandRcrmtPostNo}")
    public ResponseEntity<List<BandRecruitmentPositionResponseDTO>> getPositions(
            @PathVariable Long bandRcrmtPostNo) {
        List<BandRecruitmentPositionResponseDTO> positions = service.getPositions(bandRcrmtPostNo);
        return ResponseEntity.ok(positions);
    }

    // 3️⃣ 특정 모집포지션 삭제
    @DeleteMapping("/{rcrmtPositionId}")
    public ResponseEntity<String> deletePosition(@PathVariable Long rcrmtPositionId) {
        service.deletePosition(rcrmtPositionId);
        return ResponseEntity.ok("모집포지션 삭제 완료!");
    }
}
