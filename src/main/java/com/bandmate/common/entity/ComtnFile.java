package com.bandmate.common.entity;

import java.time.LocalDate;

import lombok.Data;

@Data
public class ComtnFile {
    private Long fileNo;                		// FILE_NO
    private String originalFileName;    		// ORGNL_FILE_NM
    private String storageFileName;     		// STRG_FILE_NM
    private String filePath;            		// FILE_PATH
    private Long fileSize;            			// FILE_SZ
    private LocalDate fileRegistrationDate;  	// FILE_REG_YMD
}
