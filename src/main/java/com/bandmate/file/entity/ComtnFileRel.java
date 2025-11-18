package com.bandmate.file.entity;

import lombok.Data;

@Data
public class ComtnFileRel {
    private Long fileRelationSerial;    // FILE_REL_SN
    private String targetTypeId;        // TRGT_TYPE_ID
    private String fileIdx;             // FILE_IDX
    private String tableName;           // TBL_NM
    private String typeCode;            // TYPE_CD
}
