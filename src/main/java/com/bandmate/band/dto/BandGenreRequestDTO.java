package com.bandmate.band.dto;

public class BandGenreRequestDTO {
    private Long bandId;     // 클라이언트에서 보낼 밴드 ID
    private String genreCd;  // 클라이언트에서 선택한 장르 코드

    public BandGenreRequestDTO() {}

    public Long getBandId() { return bandId; }
    public void setBandId(Long bandId) { this.bandId = bandId; }

    public String getGenreCd() { return genreCd; }
    public void setGenreCd(String genreCd) { this.genreCd = genreCd; }
}
