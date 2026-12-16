package com.building.ui.layout.constraints;

public class GridConstraints implements LayoutConstraints {
    private final int row;
    private final int column;

    public GridConstraints(int row, int column) {
        if (row < 0 || column < 0) {
            throw new IllegalArgumentException("Row and column cannot be negative");
        }
        this.row = row;
        this.column = column;
    }

    public int getRow() {
        return row;
    }

    public int getColumn() {
        return column;
    }
}
