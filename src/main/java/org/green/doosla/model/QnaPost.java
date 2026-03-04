package org.green.doosla.model;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonProperty;

public class QnaPost {
	private Long qnaNo;
	private Integer boardNo;
	private String accountId;
	private String typeTitle;
	private String qContent;
	private String aContent;
	@JsonProperty("isAnswered")
	private boolean isAnswered;
	private LocalDateTime qDate;
	private LocalDateTime aDate;
	@JsonProperty("isDeleted")
	private boolean isDeleted;

	public QnaPost() {
	}

	public QnaPost(String typeTitle, String qContent) {
		this.typeTitle = typeTitle;
		this.qContent = qContent;
	}

	public QnaPost(String accountId, String typeTitle, String qContent) {
		this.accountId = accountId;
		this.typeTitle = typeTitle;
		this.qContent = qContent;
	}

	public Long getQnaNo() {
		return qnaNo;
	}

	public void setQnaNo(Long qnaNo) {
		this.qnaNo = qnaNo;
	}

	public Integer getBoardNo() {
		return boardNo;
	}

	public void setBoardNo(Integer boardNo) {
		this.boardNo = boardNo;
	}

	public String getAccountId() {
		return accountId;
	}

	public void setAccountId(String accountId) {
		this.accountId = accountId;
	}

	public String getTypeTitle() {
		return typeTitle;
	}

	public void setTypeTitle(String typeTitle) {
		this.typeTitle = typeTitle;
	}

	public String getQContent() {
		return qContent;
	}

	public void setQContent(String qContent) {
		this.qContent = qContent;
	}

	public String getAContent() {
		return aContent;
	}

	public void setAContent(String aContent) {
		this.aContent = aContent;
	}

	public boolean isAnswered() {
		return isAnswered;
	}

	public void setAnswered(boolean isAnswered) {
		this.isAnswered = isAnswered;
	}

	public LocalDateTime getQDate() {
		return qDate;
	}

	public void setQDate(LocalDateTime qDate) {
		this.qDate = qDate;
	}

	public LocalDateTime getADate() {
		return aDate;
	}

	public void setADate(LocalDateTime aDate) {
		this.aDate = aDate;
	}

	public boolean isDeleted() {
		return isDeleted;
	}

	public void setDeleted(boolean isDeleted) {
		this.isDeleted = isDeleted;
	}

	@Override
	public String toString() {
		return "QnaPost [qnaNo=" + qnaNo + ", boardNo=" + boardNo + ", accountId=" + accountId + ", typeTitle="
				+ typeTitle + ", qContent=" + qContent + ", aContent=" + aContent + ", isAnswered=" + isAnswered
				+ ", qDate=" + qDate + ", aDate=" + aDate + ", isDeleted=" + isDeleted + "]";
	}

	@Override
	public boolean equals(Object o) {
		if (o == null || !(o instanceof QnaPost)) {
			return false;
		}

		QnaPost other = (QnaPost) o;
		return this.qnaNo == other.getQnaNo();
	}
}
