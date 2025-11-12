package com.bandmate.band.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.bandmate.band.dto.BandRequestDTO;
import com.bandmate.band.entity.Band;
import com.bandmate.band.service.BandService;

@RestController
@RequestMapping("/api")
public class BandController {

    private final BandService bandService;

    public BandController(BandService bandService) {
        this.bandService = bandService;
    }

    @PostMapping("/bands")
    public ResponseEntity<String> createBand(@RequestBody BandRequestDTO dto) {

        // DTO를 Entity로 바꾸는 과정
        Band band = new Band(
            dto.getBandNm(),
            dto.getAreaCd(),
            dto.getSexdstnCd(),
            dto.getBandFndnYmd(),
            dto.getRprsFileId()
        );

        // Service 직원에게 맡기기
        bandService.createBand(band);

        return ResponseEntity.ok("밴드 생성 완료!");
    }
}
