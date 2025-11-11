//package com.bandmate.auth.dto;
//
//import java.time.LocalDate;
//import java.time.LocalDateTime;
//
//import org.springframework.security.core.userdetails.UserDetails;
//
//import lombok.Builder;
//import lombok.Getter;
//import lombok.NoArgsConstructor;
//
//public class Account {
//
//	@Entity
//	@Getter
//	@NoArgsConstructor
//	public class Account implements UserDetails {
//		
//		@Id
//		private String mbrId;
//		
//		private String mbrPswd;
//		
//		private String mbrEml;
//		
//		@Column(name = "MBR_GRD_CD")
//		private String mbrGrdCd;
//		
//		@Column(name = "NKNM", nullable = false, unique = true)
//		private String nknm;
//
//		@Column(name = "BRDT")
//		private LocalDate brdt;
//		
//		@Column(name = "WHDWL_YN")
//		private char whdwlYn;
//		
//		@Column(name = "PROFILE_FILE_ID")
//		private Long profileFileId;
//		
//		@Column(name = "ACT_AREA_CD")
//		private String actAreaCd;
//		
//		@Column(name = "SEXDSTN_CD")
//		private String sexdstnCd;
//		
//		@Column(name = "JOIN_DT")
//		private LocalDateTime joinDt;
//		
//		@Column(name = "LAST_LGN_DT")
//		private LocalDateTime lastLgnDt;
//		
//		@Column(name = "POSITION_CD")
//		private String positionCd;
//
//		@Builder
//		public Member(String memberId, String mbrPswd, String mbrEml, String nknm, String mbrGrdCd) {
//			this.mbrId = mbrId;
//			this.mbrPswd = mbrPswd;
//			this.mbrEml = mbrEml;
//			this.nknm = nknm;
//	        this.mbrGrdCd = mbrGrdCd;
//	        this.whdwlYn = 'N';
//	        this.joinDt = LocalDateTime.now();
//		}
//}
