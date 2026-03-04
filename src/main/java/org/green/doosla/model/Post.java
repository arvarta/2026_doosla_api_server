package org.green.doosla.model;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonProperty;

public class Post {
	private Long postNo;
	private Integer boardNo;
	private String accountId;
	private String title;
	private String content;
	private LocalDateTime createdAt;
	private int views;
	private int likes;
	@JsonProperty("isFixed") // JSON의 키값과 변수명을 강제로 매핑
	private boolean isFixed;
	@JsonProperty("isDeleted")
	private boolean isDeleted;
	@JsonProperty("isCmtable")
	private boolean isCmtable;

	public Post() {
	}

	// 게시글 수정용 생성자
	public Post(String accountId, String title, String content, boolean isCmtable) {
		this.accountId = accountId;
		this.title = title;
		this.content = content;
		this.isCmtable = isCmtable;
	}

	// 게시글 작성용 생성자
	public Post(Integer boardNo, String accountId, String title, String content, boolean isCmtable) {
		this.boardNo = boardNo;
		this.accountId = accountId;
		this.title = title;
		this.content = content;
		this.isCmtable = isCmtable;
	}

	// 관리자 공지글 작성용 생성자
	public Post(Integer boardNo, String accountId, String title, String content, boolean isFixed, boolean isCmtable) {
		this.boardNo = boardNo;
		this.accountId = accountId;
		this.title = title;
		this.content = content;
		this.isFixed = isFixed;
		this.isCmtable = isCmtable;
	}

	public Long getPostNo() {
		return postNo;
	}

	public void setPostNo(Long postNo) {
		this.postNo = postNo;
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

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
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

	public int getViews() {
		return views;
	}

	public void setViews(int views) {
		this.views = views;
	}

	public int getLikes() {
		return likes;
	}

	public void setLikes(int likes) {
		this.likes = likes;
	}

	public boolean isFixed() {
		return isFixed;
	}

	public void setFixed(boolean isFixed) {
		this.isFixed = isFixed;
	}

	public boolean isDeleted() {
		return isDeleted;
	}

	public void setDeleted(boolean isDeleted) {
		this.isDeleted = isDeleted;
	}
	
	public boolean isCmtable() {
		return isCmtable;
	}

	public void setCmtable(boolean isCmtable) {
		this.isCmtable = isCmtable;
	}

	@Override
	public String toString() {
		return "Post [postNo=" + postNo + ", boardNo=" + boardNo + ", accountId=" + accountId + ", title=" + title
				+ ", content=" + content + ", createdAt=" + createdAt + ", views=" + views + ", likes=" + likes
				+ ", isFixed=" + isFixed + ", isDeleted=" + isDeleted + ", isCmtable=" + isCmtable + "]";
	}

	@Override
	public boolean equals(Object o) {
		if (o == null || !(o instanceof Post)) {
			return false;
		}
		Post other = (Post) o;
		return this.postNo == other.getPostNo();
	}

}
