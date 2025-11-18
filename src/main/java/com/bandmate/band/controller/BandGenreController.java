package com.bandmate.band.controller;

import org.springframework.web.bind.annotation.*;
import java.util.List;
import com.bandmate.band.dto.BandGenreRequestDTO;
import com.bandmate.band.dto.BandGenreResponseDTO;
import com.bandmate.band.service.BandGenreService;

@RestController
@RequestMapping("api/band/genre")
public class BandGenreController {

    private final BandGenreService bandGenreService;

    public BandGenreController(BandGenreService bandGenreService) {
        this.bandGenreService = bandGenreService;
    }

    // 1️⃣ 밴드에 장르 추가
    @PostMapping
    public void addBandGenre(@RequestBody BandGenreRequestDTO request) {
        bandGenreService.addBandGenre(request);
    }

    // 2️⃣ 밴드별 장르 조회
    @GetMapping("/{bandId}")
    public List<BandGenreResponseDTO> getBandGenres(@PathVariable Long bandId) {
        return bandGenreService.getBandGenres(bandId);
    }

    // 3️⃣ 밴드별 장르 삭제
    @DeleteMapping("/{bandId}")
    public void deleteBandGenres(@PathVariable Long bandId) {
        bandGenreService.deleteBandGenres(bandId);
    }
}
