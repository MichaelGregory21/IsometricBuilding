package com.building.ui.layout.layouts;

import java.awt.Dimension;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.building.ui.UIElement;
import com.building.ui.container.UIContainer;
import com.building.ui.layout.CrossAlignment;
import com.building.ui.layout.SizeSpec;
import com.building.ui.layout.constraints.GridConstraints;
import com.building.ui.layout.constraints.LayoutConstraints;

public class GridLayout implements UILayout {

    private final int columns;

    private final int horizontalGap;
    private final int verticalGap;

    private final CrossAlignment horizontalAlignment;
    private final CrossAlignment verticalAlignment;

    private record CellPosition(int row, int column) {}

    private record GridPlacement(List<CellPosition> positions, int rows) {}

    public GridLayout(int columns) {
        this(columns, 0, 0);
    }

    public GridLayout(int columns, int horizontalGap, int verticalGap) {
        this(columns, horizontalGap, verticalGap, CrossAlignment.START, CrossAlignment.START);
    }

    public GridLayout(int columns, int horizontalGap, int verticalGap, CrossAlignment horizontalAlignment, CrossAlignment verticalAlignment) {
        if (columns <= 0) {
            throw new IllegalArgumentException("Number of columns must be positive");
        }
        if (horizontalGap < 0 || verticalGap < 0) {
            throw new IllegalArgumentException("Vertical and horizontal gap must be positive");
        }
        this.columns = columns;
        this.horizontalGap = horizontalGap;
        this.verticalGap = verticalGap;
        this.horizontalAlignment = horizontalAlignment;
        this.verticalAlignment = verticalAlignment;
    }

    @Override
    public void arrange(UIContainer container) {
        List<UIElement> children = container.getChildren();
        if (children.isEmpty()) {return;}

        GridPlacement placement = resolvePlacement(container);
        Insets padding = container.getPadding();

        double availableWidth = Math.max(0, container.getWidth() - padding.left - padding.right);
        double availableHeight = Math.max(0, container.getHeight() - padding.top - padding.bottom);

        int rows = placement.rows();

        double cellWidth = Math.max(0, (availableWidth - horizontalGap * (columns - 1)) / columns);

        double cellHeight = Math.max(0, (availableHeight - verticalGap * (rows - 1)) / rows);
        
        for (int i = 0; i < children.size(); i++) {
            UIElement child = children.get(i);
            CellPosition position = placement.positions().get(i);

            int column = position.column();
            int row = position.row();

            double cellX = padding.left + column * (cellWidth + horizontalGap);
            double cellY = padding.top + row * (cellHeight + verticalGap);

            Insets childPadding = child.getPadding();
            Dimension preferred = child.getPreferredSize();

            double childWidth = calculateSize(child.getWidthSpec(), preferred.width, childPadding.left + childPadding.right, cellWidth);
            double childHeight = calculateSize(child.getHeightSpec(), preferred.height, childPadding.top + childPadding.bottom, cellHeight);

            double x = cellX + calculateAlignment(cellWidth, childWidth, horizontalAlignment);
            double y = cellY + calculateAlignment(cellHeight, childHeight, verticalAlignment);

            child.setBounds(x, y, childWidth, childHeight);
        }
    }

    private GridPlacement resolvePlacement(UIContainer container) {
        List<UIElement> children = container.getChildren();
        List<CellPosition> positions = new ArrayList<>(java.util.Collections.nCopies(children.size(), null));

        Set<Long> occupied = new HashSet<>();
        int rows = 0;

        for (int i = 0; i < children.size(); i++) {
            LayoutConstraints constraints = container.getConstraints(children.get(i));

            if (constraints == null) {
                continue;
            }

            GridConstraints gridConstraints = (GridConstraints) constraints;

            int row = gridConstraints.getRow();
            int column = gridConstraints.getColumn();

            if (column >= columns) {
                throw new IllegalArgumentException("Grid constraint column exceeds the number of columns");
            }

            long cellKey = (long) row * columns + column;

            if (!occupied.add(cellKey)) {
                throw new IllegalArgumentException("Multiple children cannot occupy the same grid cell");
            }

            positions.set(i, new CellPosition(row, column));
            rows = Math.max(rows, row + 1);
        }

        long nextCell = 0;
        for (int i = 0; i < children.size(); i++) {
            if (positions.get(i) != null) {
                continue;
            }
            while (occupied.contains(nextCell)) {
                nextCell++;
            }

            int row = (int) (nextCell / columns);
            int column = (int) (nextCell % columns);

            positions.set(i, new CellPosition(row, column));
            occupied.add(nextCell);

            rows = Math.max(rows, row + 1);
            nextCell++;
        }

        return new GridPlacement(positions, rows);
    }

    private double calculateAlignment(double availableSize, double childSize, CrossAlignment alignment) {
        return switch (alignment) {
            case START, STRETCH -> 0;
            case CENTER -> (availableSize - childSize) / 2.0;
            case END -> availableSize - childSize;
        };
    }

    private double calculateSize(SizeSpec spec, double preferredSize, double padding, double availableSize) {
        double requested = switch(spec.getType()) {
            case FIXED -> spec.getValue();
            case PROPORTIONAL -> availableSize * spec.getValue();
            case FILL -> availableSize;
            case PREFERRED -> preferredSize + padding;
        };

        double constrained = Math.max(spec.getMinSize(), Math.min(requested, spec.getMaxSize()));

        return Math.min(constrained, availableSize);
    }

    @Override
    public Dimension getPreferredSize(UIContainer container) {
        List<UIElement> children = container.getChildren();

        if (children.isEmpty()) {
            Insets padding = container.getPadding();
            return new Dimension(padding.left + padding.right, padding.top + padding.bottom);
        }

        GridPlacement placement = resolvePlacement(container);

        int maxWidth = 0;
        int maxHeight = 0;

        for (UIElement child : children) {
            Dimension preferred = child.getPreferredSize();
            Insets childPadding = child.getPadding();

            int width = preferred.width + childPadding.left + childPadding.right;
            int height = preferred.height + childPadding.top + childPadding.bottom;

            maxWidth = Math.max(maxWidth, width);
            maxHeight = Math.max(maxHeight, height);
        }

        int rows = placement.rows();

        Insets padding = container.getPadding();
        int width = columns * maxWidth + (columns - 1) * horizontalGap + padding.left + padding.right;
        int height = rows * maxHeight + (rows - 1) * verticalGap + padding.top + padding.bottom;

        return new Dimension(width, height);

    }

    @Override
    public boolean supportsConstraints(LayoutConstraints constraints) {
        return constraints instanceof GridConstraints || constraints == null;
    }

    
    
}
