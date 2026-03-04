package org.green.doosla.model;

public class Board {
	private Integer boardNo;
	private String name;
	private int categoryNo;

	public Board() {
	}

	public Board(String name, int categoryNo) {
		this.name = name;
		this.categoryNo = categoryNo;
	}

	public Board(String name) {
		this.name = name;
	}

	public Board(Integer boardNo, String name, int categoryNo) {
		this.boardNo = boardNo;
		this.name = name;
		this.categoryNo = categoryNo;
	}

	public Integer getBoardNo() {
		return boardNo;
	}

	public void setBoardNo(Integer boardNo) {
		this.boardNo = boardNo;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public int getCategoryNo() {
		return categoryNo;
	}

	public void setCategoryNo(int categoryNo) {
		this.categoryNo = categoryNo;
	}

	@Override
	public boolean equals(Object o) {
		if (o == null || !(o instanceof Board)) {
			return false;
		}
		Board other = (Board) o;
		return this.boardNo == other.getBoardNo();
	}

}
