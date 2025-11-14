package com.bandmate.band.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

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

    @PostMapping("/band")
    public ResponseEntity<String> createBand(@RequestBody BandRequestDTO dto) {

        Band band = new Band(
            dto.getBandNm(),
            dto.getAreaCd(),
            dto.getSexdstnCd(),
            dto.getBandFndnYmd(),
            dto.getRprsFileIdx()
        );

        bandService.createBand(band);

        return ResponseEntity.ok("밴드 생성 완료!");
    }
}
