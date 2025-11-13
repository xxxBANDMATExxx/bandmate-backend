package com.bandmate.band.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BandRecruitmentResponseDTO {
    private Long bandRcrmtPostNo; // PK
    private Long bandId;
    private String prfBgngAgeCd;
    private String prfEndAgeCd;
    private String areaCd;
    private Long postNo;
    private String useYn;
}
