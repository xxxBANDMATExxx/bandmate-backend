package com.bandmate.studio.dto.studioPost;

import lombok.Data;

@Data
public class StudioPostCreateRequestDTO {

    private Long studioSn;
    private String title;
    private String content;
    private String reservableBeginningTime;
    private String reservableEndTime;
	
}
