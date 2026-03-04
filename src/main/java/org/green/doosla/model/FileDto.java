package org.green.doosla.model;

import java.time.LocalDateTime;

public class FileDto {

	private Long fileNo;
	private String name;
	private String realName;
	private LocalDateTime createdAt;
	private Long postNo;
	private Long qnaNo;

	public FileDto() {
	}

	public FileDto(String name, String realName, LocalDateTime createdAt, Long postNo) {
		super();
		this.name = name;
		this.realName = realName;
		this.createdAt = createdAt;
		this.postNo = postNo;
	}

	public FileDto(Long fileNo, String name, String realName, LocalDateTime createdAt, Long postNo) {
		super();
		this.fileNo = fileNo;
		this.name = name;
		this.realName = realName;
		this.createdAt = createdAt;
		this.postNo = postNo;
	}

	public Long getQnaNo() {
		return qnaNo;
	}

	public void setQnaNo(Long qnaNo) {
		this.qnaNo = qnaNo;
	}

	public Long getPostNo() {
		return postNo;
	}

	public void setPostNo(Long postNo) {
		this.postNo = postNo;
	}

	public Long getFileNo() {
		return fileNo;
	}

	public void setFileNo(Long fileNo) {
		this.fileNo = fileNo;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getRealName() {
		return realName;
	}

	public void setRealName(String realName) {
		this.realName = realName;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(LocalDateTime createdAt) {
		this.createdAt = createdAt;
	}

	@Override
	public String toString() {
		return "File [fileNo=" + fileNo + ", name=" + name + ", realName=" + realName + ", createdAt=" + createdAt
				+ "]";
	}

	@Override
	public boolean equals(Object o) {
		if (o == null || !(o instanceof FileDto)) {
			return false;
		}
		FileDto other = (FileDto) o;
		return this.fileNo == other.getFileNo();

	}

}
