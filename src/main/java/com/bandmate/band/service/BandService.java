package com.bandmate.band.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bandmate.band.dto.BandRequestDTO;
import com.bandmate.band.entity.Band;
import com.bandmate.band.mapper.BandMapper;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class BandService {

    private final BandMapper bandMapper;

    @Transactional
    public void createBand(BandRequestDTO dto, Long mbrId) {
        bandMapper.insertBand(dto, mbrId);
    }

    public List<Band> getBandList() {
        return bandMapper.selectAllBands();
    }

    public List<Band> getMyMasterBands(Long mbrId) {
        return bandMapper.selectBandsByMaster(mbrId);
    }

    public Band getBandById(Long bandId) {
        return bandMapper.selectBandById(bandId);
    }
}
