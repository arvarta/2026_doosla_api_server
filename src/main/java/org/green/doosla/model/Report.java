package org.green.doosla.model;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonProperty;

public class Report {
	private Long reportNo;
	private String accountId;
	private String targetType;
	private String targetId;
	private LocalDateTime createdAt;
	private String content;
	@JsonProperty("isSolve")
	private boolean isSolve;

	public Report() {
	}

	public Report(Long reportNo, String accountId, String targetType, String targetId, LocalDateTime createdAt,
			String content, boolean isSolve) {
		super();
		this.reportNo = reportNo;
		this.accountId = accountId;
		this.targetType = targetType;
		this.targetId = targetId;
		this.createdAt = createdAt;
		this.content = content;
		this.isSolve = isSolve;
	}

	public Report(String accountId, String targetType, String targetId, LocalDateTime createdAt, String content) {
		super();
		this.accountId = accountId;
		this.targetType = targetType;
		this.targetId = targetId;
		this.createdAt = createdAt;
		this.content = content;
	}

	public Report(String accountId, String targetType, String targetId, String content) {
		super();
		this.accountId = accountId;
		this.targetType = targetType;
		this.targetId = targetId;
		this.content = content;
	}

	public Long getReportNo() {
		return reportNo;
	}

	public void setReportNo(Long reportNo) {
		this.reportNo = reportNo;
	}

	public String getAccountId() {
		return accountId;
	}

	public void setAccountId(String accountId) {
		this.accountId = accountId;
	}

	public String getTargetType() {
		return targetType;
	}

	public void setTargetType(String targetType) {
		this.targetType = targetType;
	}

	public String getTargetId() {
		return targetId;
	}

	public void setTargetId(String targetId) {
		this.targetId = targetId;
	}

	public LocalDateTime getcreatedAt() {
		return createdAt;
	}

	public void setcreatedAt(LocalDateTime createdAt) {
		this.createdAt = createdAt;
	}

	public String getContent() {
		return content;
	}

	public void setContent(String content) {
		this.content = content;
	}

	public boolean isSolve() {
		return isSolve;
	}

	public void setSolve(boolean isSolve) {
		this.isSolve = isSolve;
	}

	@Override
	public String toString() {
		return "Report [reportNo=" + reportNo + ", accountId=" + accountId + ", targetType=" + targetType
				+ ", targetId=" + targetId + ", createdAt=" + createdAt + ", content=" + content + ", isSolve="
				+ isSolve + "]";
	}

	@Override
	public boolean equals(Object o) {
		if (o == null || !(o instanceof Report)) {
			return false;
		}
		Report other = (Report) o;
		return this.reportNo == other.getReportNo();
	}
}
