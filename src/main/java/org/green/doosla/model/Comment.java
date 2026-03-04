package org.green.doosla.model;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonProperty;

public class Comment {

	private Long commentNo;
	private Long postNo;
	private Long replyNo;
	private String accountId;
	private String content;
	private LocalDateTime createdAt;
	@JsonProperty("isDeleted")
	private boolean isDeleted;

	public Comment() {
	}
	
	// 댓글 작성용 생성자
	public Comment(Long postNo, String accountId, String content) {
		this.postNo = postNo;
		this.accountId = accountId;
		this.content = content;
	}
	
	// 답글 작성용 생성자
	public Comment(Long postNo, Long replyNo, String accountId, String content) {
		this.postNo = postNo;
		this.replyNo = replyNo;
		this.accountId = accountId;
		this.content = content;
	}
	
	// 댓답글 수정용 생성자
	public Comment(String content) {
		this.content = content;
	}

	public Long getCommentNo() {
		return commentNo;
	}

	public void setCommentNo(Long commentNd) {
		this.commentNo = commentNd;
	}

	public Long getPostNo() {
		return postNo;
	}

	public void setPostNo(Long postNo) {
		this.postNo = postNo;
	}

	public Long getReplyNo() {
		return replyNo;
	}

	public void setReplyNo(Long replyNo) {
		this.replyNo = replyNo;
	}

	public String getAccountId() {
		return accountId;
	}

	public void setAccountId(String accountId) {
		this.accountId = accountId;
	}

	public String getContent() {
		return content;
	}

	public void setContent(String content) {
		this.content = content;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(LocalDateTime createdAt) {
		this.createdAt = createdAt;
	}

	public boolean isDeleted() {
		return isDeleted;
	}

	public void setDeleted(boolean isDeleted) {
		this.isDeleted = isDeleted;
	}

	@Override
	public String toString() {
		return "Comment [commentNo=" + commentNo + ", postNo=" + postNo + ", replyNo=" + replyNo + ", accountId="
				+ accountId + ", content=" + content + ", createdAt=" + createdAt + ", isDeleted=" + isDeleted + "]";
	}

	@Override
	public boolean equals(Object o) {
		if (o == null || !(o instanceof Comment)) {
			return false;
		}
		Comment other = (Comment) o;
		return this.commentNo == other.getCommentNo();
	}

}
