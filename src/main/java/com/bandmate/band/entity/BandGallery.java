package com.bandmate.band.entity;

import java.time.LocalDate;
import java.util.List;

import com.bandmate.file.entity.ComtnFile;

import lombok.Data;

@Data
public class BandGallery {
	private Long bandGallerySn;
	private Long bandId;
	private String galleryTtl;
	private String galleryCn;
	private Long wrtrMbrId;
	private LocalDate regYmd;
	
	private List<ComtnFile> imageList;
}
