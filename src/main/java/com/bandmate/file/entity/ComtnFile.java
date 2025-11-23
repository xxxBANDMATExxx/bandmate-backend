package com.bandmate.file.entity;

import java.time.LocalDate;

public class ComtnFile {
	
	private String fileIdx;						// FILE_IDX
	private String originalFileName;			// ORGNL_FILE_NM
	private String storageFileName;				// STRG_FILE_NM
	private String filePath;					// FILE_PATH
	private Long fileSize;						// FILE_SZ
	private LocalDate fileRegistrationDate;		// FILE_REG_YMD
	private String fileTemporaryYesNo; 			// FILE_TEMP_YN

	public ComtnFile() {
	}

	public ComtnFile(Builder builder) {
		this.fileIdx = builder.fileIdx;
		this.originalFileName = builder.originalFileName;
		this.storageFileName = builder.storageFileName;
		this.filePath = builder.filePath;
		this.fileSize = builder.fileSize;
		this.fileRegistrationDate = builder.fileRegistrationDate;
		this.fileTemporaryYesNo = builder.fileTemporaryYesNo;
	}

	public String getfileIdx() {
		return fileIdx;
	}

	public void setfileIdx(String fileIdx) {
		this.fileIdx = fileIdx;
	}

	public String getFileOriginalName() {
		return originalFileName;
	}

	public void setFileOriginalName(String originalFileName) {
		this.originalFileName = originalFileName;
	}

	public String getStorageFileName() {
		return storageFileName;
	}

	public void setStorageFileName(String storageFileName) {
		this.storageFileName = storageFileName;
	}

	public String getFilePath() {
		return filePath;
	}

	public void setFilePath(String filePath) {
		this.filePath = filePath;
	}

	public Long getFileSize() {
		return fileSize;
	}

	public void setFileSize(Long fileSize) {
		this.fileSize = fileSize;
	}

	public LocalDate getFileRegDate() {
		return fileRegistrationDate;
	}

	public String getFileTemporaryYesNo() {
		return fileTemporaryYesNo;
	}

	public void setFileTemporaryYesNo(String fileTemporaryYesNo) {
		this.fileTemporaryYesNo = fileTemporaryYesNo;
	}

	public static Builder builder() {
		return new Builder();
	}

	@Override
	public String toString() {
		StringBuilder builder2 = new StringBuilder();
		builder2.append("FileMetaData [fileNo=");
		builder2.append(fileIdx);
		builder2.append(", originalFileName=");
		builder2.append(originalFileName);
		builder2.append(", storageFileName=");
		builder2.append(storageFileName);
		builder2.append(", filePath=");
		builder2.append(filePath);
		builder2.append(", fileSize=");
		builder2.append(fileSize);
		builder2.append(", fileRegistrationDate=");
		builder2.append(fileRegistrationDate);
		builder2.append(" fileTemporaryYesNo= ");
		builder2.append(fileTemporaryYesNo);
		builder2.append("]");
		return builder2.toString();
	}

	public static class Builder {
		private String fileIdx;
		private String originalFileName;
		private String storageFileName;
		private String filePath;
		private Long fileSize;
		private LocalDate fileRegistrationDate;
		private String fileTemporaryYesNo;

		public Builder() {
		}

		public Builder fileIDX(String fileIdx) {
			this.fileIdx = fileIdx;
			return this;
		}

		public Builder originalFileName(String originalFileName) {
			this.originalFileName = originalFileName;
			return this;
		}

		public Builder storageFileName(String storageFileName) {
			this.storageFileName = storageFileName;
			return this;
		}

		public Builder filePath(String filePath) {
			this.filePath = filePath;
			return this;
		}

		public Builder fileSize(Long fileSize) {
			this.fileSize = fileSize;
			return this;
		}

		public Builder fileRegistrationDate(LocalDate fileRegistrationDate) {
			this.fileRegistrationDate = fileRegistrationDate;
			return this;
		}
		
		public Builder fileTemporaryYesNo(String fileTemporaryYesNo) {
	        this.fileTemporaryYesNo = fileTemporaryYesNo;
	        return this;
	    }

		public ComtnFile build() {
			return new ComtnFile(this);
		}

	}
}
