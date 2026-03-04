package org.green.doosla.model;

public class LikesCheck {

	private Long postNo;
	private String accountId;

	public LikesCheck() {
	}

	public LikesCheck(Long postNo, String accountId) {
		super();
		this.postNo = postNo;
		this.accountId = accountId;
	}

	public Long getPostNo() {
		return postNo;
	}

	public void setPostNo(Long postNo) {
		this.postNo = postNo;
	}

	public String getAccountId() {
		return accountId;
	}

	public void setAccountId(String accountId) {
		this.accountId = accountId;
	}

	@Override
	public String toString() {
		return "LikesCheck [postNo=" + postNo + ", accountId=" + accountId + "]";
	}
	
	@Override
	public boolean equals(Object o) {
		if (o == null || !(o instanceof LikesCheck)) {
			return false;
		}
		LikesCheck other = (LikesCheck) o;
		return this.postNo == other.getPostNo() && this.accountId.equals(other.getAccountId());
	}
}
