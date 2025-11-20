package com.bandmate.trade.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class InstrumentHierarchyDTO {
	private String largeCategorie;
	private String largeCategorieName;
	
	private List<InstrumentEquipmentsDTO> mediumCateList;
}
