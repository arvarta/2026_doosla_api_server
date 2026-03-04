package org.green.doosla.model;

public class QnaType {
	private String typeTitle;

	public QnaType() {
	}

	public QnaType(String typeTitle) {
		this.typeTitle = typeTitle;
	}

	public String getTypeTitle() {
		return typeTitle;
	}

	public void setTypeTitle(String typeTitle) {
		this.typeTitle = typeTitle;
	}

	@Override
	public String toString() {
		return "QnaType [typeTitle=" + typeTitle + "]";
	}

}
