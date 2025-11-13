package com.bandmate.performance.entity;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * EVENTGENRE (공연 장르) 테이블과 매핑되는 Entity (MyBatis용)
 */
@Getter
@Setter
@ToString
public class EventGenre {
    private Long eventPostNo;   // EVENT_POST_NO (PK, EVENTBBS의 FK)
    private String genreCd;     // GENRE_CD (PK)
}