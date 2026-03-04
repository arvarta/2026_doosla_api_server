package org.green.doosla.model;

public class Paging {
    private int size;
    private int page;

    public Paging(int size, int page) {
        this.size = size;
        this.page = page;
    }

    public int getLimit() {
        return this.size;
    }

    public int getOffset() {
        return (this.page - 1) * this.size;
    }

}