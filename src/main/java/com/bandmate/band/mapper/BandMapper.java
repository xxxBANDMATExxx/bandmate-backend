package com.bandmate.band.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.bandmate.band.dto.BandRequestDTO;
import com.bandmate.band.entity.Band;

@Mapper
public interface BandMapper {

    void insertBand(@Param("dto") BandRequestDTO dto, @Param("mbrId") Long mbrId);

    List<Band> selectAllBands();

    List<Band> selectBandsByMaster(@Param("mbrId") Long mbrId);

    Band selectBandById(@Param("bandId") Long bandId);
}
