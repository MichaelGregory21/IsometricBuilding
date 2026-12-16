package com.building.ui.layout.constraints;

public class ListConstraints implements LayoutConstraints {

    private final int index;

    public ListConstraints(int index) {
        if (index < 0) {
            throw new IllegalArgumentException("Index cannot be negative");
        }
        this.index = index;
    }

    public int getIndex() {
        return index;
    }
}
