package com.bandmate.band.service;

import java.util.List;
import org.springframework.stereotype.Service;
import com.bandmate.band.dto.BandGenreRequestDTO;
import com.bandmate.band.dto.BandGenreResponseDTO;
import com.bandmate.band.mapper.BandGenreMapper;

@Service
public class BandGenreService {

    private final BandGenreMapper bandGenreMapper;

    public BandGenreService(BandGenreMapper bandGenreMapper) {
        this.bandGenreMapper = bandGenreMapper;
    }

    // 1️⃣ 밴드에 장르 추가
    public void addBandGenre(BandGenreRequestDTO request) {
        bandGenreMapper.insertBandGenre(request);
    }

    // 2️⃣ 밴드별 장르 조회
    public List<BandGenreResponseDTO> getBandGenres(Long bandId) {
        return bandGenreMapper.selectByBandId(bandId);
    }

    // 3️⃣ 밴드별 장르 삭제
    public void deleteBandGenres(Long bandId) {
        bandGenreMapper.deleteByBandId(bandId);
    }
}
