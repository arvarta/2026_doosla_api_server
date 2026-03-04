package org.green.doosla.model;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonProperty;

public class Employee {
	private String empId;
	@JsonProperty("empName")
	private String name;
	private String tel;
	private String birth;
	private String email;
	private String addr;
	private String rank;
	private LocalDateTime hireDate;
	private String department;

	public Employee() {
	}

	public Employee(String empId, String name, String tel, String birth, String email, String addr, String rank,
			LocalDateTime hireDate, String department) {
		super();
		this.empId = empId;
		this.name = name;
		this.tel = tel;
		this.birth = birth;
		this.email = email;
		this.addr = addr;
		this.rank = rank;
		this.hireDate = hireDate;
		this.department = department;
	}

	public String getEmpId() {
		return empId;
	}

	public void setEmpId(String empId) {
		this.empId = empId;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getTel() {
		return tel;
	}

	public void setTel(String tel) {
		this.tel = tel;
	}

	public String getBirth() {
		return birth;
	}

	public void setBirth(String birth) {
		this.birth = birth;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getAddr() {
		return addr;
	}

	public void setAddr(String addr) {
		this.addr = addr;
	}

	public String getRank() {
		return rank;
	}

	public void setRank(String rank) {
		this.rank = rank;
	}

	public LocalDateTime getHireDate() {
		return hireDate;
	}

	public void setHireDate(LocalDateTime hireDate) {
		this.hireDate = hireDate;
	}

	public String getDepartment() {
		return department;
	}

	public void setDepartment(String department) {
		this.department = department;
	}

	@Override
	public String toString() {
		return "Employee [empId=" + empId + ", name=" + name + ", tel=" + tel + ", birth=" + birth + ", email=" + email
				+ ", addr=" + addr + ", rank=" + rank + ", hireDate=" + hireDate + ", department=" + department + "]";
	}

	@Override
	public boolean equals(Object o) {
		if (o == null || !(o instanceof Employee)) {
			return false;
		}
		Employee other = (Employee) o;
		return this.empId == other.getEmpId();
	}

}