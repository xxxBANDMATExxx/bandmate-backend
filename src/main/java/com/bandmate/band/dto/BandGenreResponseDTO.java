package com.bandmate.band.dto;

public class BandGenreResponseDTO {
    private Long bandGenreId; // DB 고유번호
    private Long bandId;      // 밴드 ID
    private String genreCd;   // 장르 코드

    public BandGenreResponseDTO() {}

    public Long getBandGenreId() { return bandGenreId; }
    public void setBandGenreId(Long bandGenreId) { this.bandGenreId = bandGenreId; }

    public Long getBandId() { return bandId; }
    public void setBandId(Long bandId) { this.bandId = bandId; }

    public String getGenreCd() { return genreCd; }
    public void setGenreCd(String genreCd) { this.genreCd = genreCd; }
}
