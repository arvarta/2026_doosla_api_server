package org.green.doosla.model;

public class BoardCategory {
	private Integer categoryNo;
	private String name;

	public BoardCategory() {
	}

	public BoardCategory(Integer categoryNo, String name) {
		this.categoryNo = categoryNo;
		this.name = name;
	}

	public BoardCategory(Integer categoryNo) {
		this.categoryNo = categoryNo;
	}

	public Integer getCategoryNo() {
		return categoryNo;
	}

	public void setCategoryNo(Integer categoryNo) {
		this.categoryNo = categoryNo;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	@Override
	public String toString() {
		return "BoardCategory [categoryNo=" + categoryNo + ", name=" + name + "]";
	}

	@Override
	public boolean equals(Object o) {
		if (o == null || !(o instanceof BoardCategory)) {
			return false;
		}
		BoardCategory other = (BoardCategory) o;
		return this.categoryNo == other.getCategoryNo();
	}

}
