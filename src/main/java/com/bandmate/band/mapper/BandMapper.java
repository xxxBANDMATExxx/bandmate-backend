package com.bandmate.band.mapper;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;

import com.bandmate.band.entity.Band;

@Mapper
public interface BandMapper {

    @Insert("INSERT INTO BAND (band_nm, area_cd, sexdstn_cd, band_fndn_ymd, rprs_file_idx, frst_reg_ymd) " +
            "VALUES (#{bandNm}, #{areaCd}, #{sexdstnCd}, #{bandFndnYmd}, #{rprsFileIdx}, NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "bandId")
    void insertBand(Band band);
}
