package com.bandmate.band.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import com.bandmate.band.dto.BandRequestDTO;
import com.bandmate.band.entity.Band;
import com.bandmate.band.service.BandService;
import com.bandmate.security.model.CustomUserDetails;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/band")
@RequiredArgsConstructor
public class BandController {

    private final BandService bandService;

    // 밴드 생성
    @PostMapping("/create")
    public ResponseEntity<String> createBand(
            @ModelAttribute BandRequestDTO dto,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        Long mbrId = userDetails.getMemberInfo().getMemberId();
        bandService.createBand(dto, mbrId);
        return ResponseEntity.ok("밴드 생성 완료!");
    }

    // 전체 밴드 목록 조회
    @GetMapping("/list")
    public ResponseEntity<List<Band>> getBandList() {
        List<Band> list = bandService.getBandList();
        return ResponseEntity.ok(list);
    }

//    // 내가 마스터인 밴드 목록 조회
//    @GetMapping("/my-master-bands")
//    public ResponseEntity<List<Band>> getMyMasterBands(@AuthenticationPrincipal CustomUserDetails userDetails) {
//        Long mbrId = userDetails.getMemberInfo().getMemberId();
//        List<Band> list = bandService.getMyMasterBands(mbrId);
//        return ResponseEntity.ok(list);
//    }

    // 밴드 상세 조회
    @GetMapping("/{bandId}")
    public ResponseEntity<Band> getBand(@PathVariable Long bandId) {
        Band band = bandService.getBandById(bandId);
        if (band == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(band);
    }
}
