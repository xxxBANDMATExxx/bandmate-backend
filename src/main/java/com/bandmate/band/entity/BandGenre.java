package com.bandmate.band.entity;


public class BandGenre {

	
	private Long bandGenreSn;
	
	private Long bandId;     

    private String genreCd;

    
    public BandGenre() {}

    public BandGenre(Long bandId, String genreCd) {
        this.bandId = bandId;
        this.genreCd = genreCd;
    }
    
    // getter, setter
    public Long getBandGenreSn() { return bandGenreSn; }
    public void getBandGenreSn(Long bandGenreSn) { this.bandGenreSn = bandGenreSn; }
    
    public Long getBandId() { return bandId; }
    public void setBandId(Long bandId) { this.bandId = bandId; }
    
    public String getGenreCd() { return genreCd; }
    public void setGenreCd(String genreCd) { this.genreCd = genreCd; }
}