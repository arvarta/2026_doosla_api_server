package org.green.doosla.model;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonProperty;

public class Account {

	private String accountId;
	private String empId;
	private String pw;
	private String nick;
	@JsonProperty("isAccess")
	private boolean isAccess;
	@JsonProperty("isAdmin")
	private boolean isAdmin;
	@JsonProperty("isBanned")
	private boolean isBanned;
	private LocalDateTime banDate;

	// 기본 생성자
	public Account() {
	}

	
	public Account(String accountId) {
		this.accountId = accountId;
	}



	// 비밀번호 검사용 생성자
	public Account(String accountId, String pw) {
		this.accountId = accountId;
		this.pw = pw;
	}

	// 내 정보 수정용 생성자
	public Account(String accountId, String pw, String nick) {
		this.accountId = accountId;
		this.pw = pw;
		this.nick = nick;
	}

	// 사용자가 승인 요청을 할 때 사용하는 생성자
	public Account(String accountId, String empId, String pw, String nick) {
		this.accountId = accountId;
		this.empId = empId;
		this.pw = pw;
		this.nick = nick;
	}

	public String getAccountId() {
		return accountId;
	}

	public void setAccountId(String accountId) {
		this.accountId = accountId;
	}

	public String getEmpId() {
		return empId;
	}

	public void setEmpId(String empId) {
		this.empId = empId;
	}

	public String getPw() {
		return pw;
	}

	public void setPw(String pw) {
		this.pw = pw;
	}

	public String getNick() {
		return nick;
	}

	public void setNick(String nick) {
		this.nick = nick;
	}

	public boolean isAccess() {
		return isAccess;
	}

	public void setAccess(boolean isAccess) {
		this.isAccess = isAccess;
	}

	public boolean isAdmin() {
		return isAdmin;
	}

	public void setAdmin(boolean isAdmin) {
		this.isAdmin = isAdmin;
	}

	public boolean isBan() {
		return isBanned;
	}

	public void setBan(boolean isBan) {
		this.isBanned = isBan;
	}

	public LocalDateTime getBanDate() {
		return banDate;
	}

	public void setBanDate(LocalDateTime banDate) {
		this.banDate = banDate;
	}

	@Override
	public String toString() {
		return "Account [accountId=" + accountId + ", empId=" + empId + ", pw=" + pw + ", nick=" + nick + ", isAccess="
				+ isAccess + ", isAdmin=" + isAdmin + ", isBanned=" + isBanned + ", banDate=" + banDate + "]";
	}

	@Override
	public boolean equals(Object o) {
		if (o == null || !(o instanceof Account)) {
			return false;
		}
		Account other = (Account) o;
		return this.accountId == other.getAccountId();
	}

}
