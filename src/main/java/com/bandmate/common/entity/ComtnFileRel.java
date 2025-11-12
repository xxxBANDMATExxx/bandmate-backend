package com.bandmate.common.entity;

import lombok.Data;

@Data
public class ComtnFileRel {
    private Long fileRelationSerial;    // FILE_REL_SN
    private String targetTypeId;        // TRGT_TYPE_ID
    private Long fileNo;                // FILE_NO
    private String tableName;           // TBL_NM
    private String typeCode;            // TYPE_CD
}
