package com.bandmate.band.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BandRecruitmentRequestDTO {
    private Long bandId;
    private Long bandRcrmtPostNo;
    private String prfBgngAgeCd;
    private String prfEndAgeCd;
    private String areaCd;
    private Long postNo;
    private String useYn;
}
