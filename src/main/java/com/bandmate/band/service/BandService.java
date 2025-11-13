package com.bandmate.band.service;

import org.springframework.stereotype.Service;
import com.bandmate.band.entity.Band;
import com.bandmate.band.mapper.BandMapper;

@Service
public class BandService {

    private final BandMapper bandMapper;

    public BandService(BandMapper bandMapper) {
        this.bandMapper = bandMapper;
    }

    public void createBand(Band band) {
        bandMapper.insertBand(band);
    }
}
