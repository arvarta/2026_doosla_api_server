package org.green.doosla.model;

import java.time.LocalDateTime;

public class Notification {
	private Long notiNo;
	private String recipientId;
	private String notiType; // "COMMENT", "REPLY", "QNA"
	private Long targetNo;
	private LocalDateTime createdAt;
	private String content;

	public Notification() {
	}

	public String getContent() {
		return content;
	}

	public void setContent(String content) {
		this.content = content;
	}

	public Long getNotiNo() {
		return notiNo;
	}

	public void setNotiNo(Long notiNo) {
		this.notiNo = notiNo;
	}

	public String getRecipientId() {
		return recipientId;
	}

	public void setRecipientId(String recipientId) {
		this.recipientId = recipientId;
	}

	public String getNotiType() {
		return notiType;
	}

	public void setNotiType(String notiType) {
		this.notiType = notiType;
	}

	public Long getTargetNo() {
		return targetNo;
	}

	public void setTargetNo(Long targetNo) {
		this.targetNo = targetNo;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(LocalDateTime createdAt) {
		this.createdAt = createdAt;
	}

	@Override
	public String toString() {
		return "Notification [notiNo=" + notiNo + ", recipientId=" + recipientId + ", notiType=" + notiType
				+ ", targetNo=" + targetNo + ", createdAt=" + createdAt + ", content=" + content + "]";
	}

	@Override
	public boolean equals(Object o) {
		if (o == null || !(o instanceof Notification)) {
			return false;
		}
		Notification other = (Notification) o;
		return notiNo == other.getNotiNo();
	}
}