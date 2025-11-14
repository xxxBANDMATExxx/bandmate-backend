package com.bandmate.band.entity;

// JPA 어노테이션 임포트 제거 (빨간 줄의 원인)

// @Entity (제거)
// @Table(name = "BANDGENRE") (제거)
public class BandGenre {

    // @Id (제거)
    // @GeneratedValue(strategy = GenerationType.IDENTITY) (제거)
    // @Column(name = "BAND_GENRE_ID") (제거)
    private Long id;

    // @ManyToOne (제거)
    // @JoinColumn(name = "BAND_ID") (제거)
    private Band band;

    // @Column(name = "GENRE_ID") (제거)
    private String genreCd;

    // getter, setter
}