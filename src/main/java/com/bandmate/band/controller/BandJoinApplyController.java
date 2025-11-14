package com.bandmate.band.controller;

import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.bandmate.band.dto.BandJoinApplyRequestDTO;
import com.bandmate.band.dto.BandJoinApplyResponseDTO;
import com.bandmate.band.service.BandJoinApplyService;

@RestController
@RequestMapping("/api/band/join")
public class BandJoinApplyController {

    private final BandJoinApplyService service;

    public BandJoinApplyController(BandJoinApplyService service) {
        this.service = service;
    }

    // 1️⃣ 가입신청 추가
    @PostMapping
    public ResponseEntity<String> addJoinApply(@RequestBody BandJoinApplyRequestDTO dto) {
        service.addJoinApply(dto);
        return ResponseEntity.ok("가입신청 등록 완료!");
    }

    // 2️⃣ 모집글별 신청 조회
    @GetMapping("/{bandRcrmtPostNo}")
    public ResponseEntity<List<BandJoinApplyResponseDTO>> getJoinApplies(@PathVariable Long bandRcrmtPostNo) {
        List<BandJoinApplyResponseDTO> list = service.getJoinApplies(bandRcrmtPostNo);
        return ResponseEntity.ok(list);
    }

    // 3️⃣ 특정 가입신청 삭제
    @DeleteMapping("/{bandJoinAplyId}")
    public ResponseEntity<String> deleteJoinApply(@PathVariable Long bandJoinAplyId) {
        service.deleteJoinApply(bandJoinAplyId);
        return ResponseEntity.ok("가입신청 삭제 완료!");
    }

    // 4️⃣ 신청 상태 변경 (승인/거절 등)
    @PutMapping
    public ResponseEntity<String> updateJoinStatus(@RequestBody BandJoinApplyRequestDTO dto) {
        service.updateJoinStatus(dto);
        return ResponseEntity.ok("가입상태 변경 완료!");
    }
}
