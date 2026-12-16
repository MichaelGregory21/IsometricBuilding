package com.building.ui.layout.layouts;

import java.awt.Dimension;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.building.ui.UIElement;
import com.building.ui.container.UIContainer;
import com.building.ui.layout.CrossAlignment;
import com.building.ui.layout.SizeSpec;
import com.building.ui.layout.constraints.LayoutConstraints;
import com.building.ui.layout.constraints.ListConstraints;

public class FlowLayout implements UILayout {

    private final int horizontalGap;
    private final int verticalGap;

    private final CrossAlignment horizontalAlignment;
    private final CrossAlignment verticalAlignment;

    private record FlowItem(UIElement element, double width, double height) {}
    private record FlowRow(List<FlowItem> items, double height) {}
    
    public FlowLayout() {
        this(0, 0);
    }

    public FlowLayout(int horizontalGap, int verticalGap) {
        this(horizontalGap, verticalGap, CrossAlignment.START, CrossAlignment.START);
    }

    public FlowLayout(int horizontalGap, int verticalGap, CrossAlignment horizontalAlignment, CrossAlignment verticalAlignment) {
        if (horizontalGap < 0 || verticalGap < 0) {
            throw new IllegalArgumentException("Gaps must be non-negative");
        }
        this.horizontalGap = horizontalGap;
        this.verticalGap = verticalGap;

        this.horizontalAlignment = horizontalAlignment;
        this.verticalAlignment = verticalAlignment;
    }

    @Override
    public void arrange(UIContainer container) {
        Insets padding = container.getPadding();
        double availableWidth = Math.max(0, container.getWidth() - padding.left - padding.right);
        double availableHeight = Math.max(0, container.getHeight() - padding.top - padding.bottom);

        List<FlowRow> rows = createRows(container, availableWidth, availableHeight);

        double y = padding.top;

        for (FlowRow row : rows) {
            double rowWidth = calculateRowWidth(row);
            double remainingWidth = Math.max(0, availableWidth - rowWidth);

            double x = switch (horizontalAlignment) {
                case START, STRETCH -> padding.left;
                case CENTER -> padding.left + remainingWidth / 2.0;
                case END -> padding.left + remainingWidth;
            };

            double extraWidth = horizontalAlignment == CrossAlignment.STRETCH && !row.items().isEmpty() ? remainingWidth / row.items().size() : 0;
            
            for (FlowItem item : row.items()) {
                double width = item.width() + extraWidth;

                double height = verticalAlignment == CrossAlignment.STRETCH ? row.height() : item.height();

                double childY = y + calculateAlignment(row.height(), height, verticalAlignment);

                item.element().setBounds(x, childY, width, height);

                x += width + horizontalGap;
            }

            y += row.height() + verticalGap;
        }
        
    }   

    private List<FlowRow> createRows(UIContainer container, double availableWidth, double availableHeight) {
        List<UIElement> children = resolveChildren(container);
        List<FlowRow> rows = new ArrayList<>();

        List<FlowItem> currentItems = new ArrayList<>();
        double currentWidth = 0;
        double currentHeight = 0;

        for (UIElement child : children) {
            Insets childPadding = child.getPadding();
            Dimension preferred = child.getPreferredSize();

            SizeSpec widthSpec = child.getWidthSpec();
            SizeSpec heightSpec = child.getHeightSpec();

            double childWidth = calculateSize(widthSpec, preferred.width, childPadding.left + childPadding.right, availableWidth);
            double childHeight = calculateSize(heightSpec, preferred.height, childPadding.top + childPadding.bottom, availableHeight);

            boolean fillWidth = widthSpec.getType() == SizeSpec.Type.FILL;

            double requiredWidth = currentItems.isEmpty() ? childWidth : currentWidth + horizontalGap + childWidth;

            if (fillWidth && !currentItems.isEmpty()) {
                double remaining = availableWidth - currentWidth - horizontalGap;

                if (remaining <= 0) {
                    rows.add(new FlowRow(currentItems, currentHeight));
                    currentItems = new ArrayList<>();
                    currentWidth = 0;
                    currentHeight = 0;
                    childWidth = availableWidth;
                } else {
                    childWidth = remaining;
                }
            } else if (!currentItems.isEmpty() && requiredWidth > availableWidth) {
                rows.add(new FlowRow(currentItems, currentHeight));

                currentItems = new ArrayList<>();
                currentWidth = 0;
                currentHeight = 0;
            }

            currentItems.add(new FlowItem(child, childWidth, childHeight));

            currentWidth += currentItems.size() == 1 ? childWidth : horizontalGap + childWidth;
            currentHeight = Math.max(currentHeight, childHeight);

            if (fillWidth) {
                rows.add(new FlowRow(currentItems, currentHeight));

                currentItems = new ArrayList<>();
                currentWidth = 0;
                currentHeight = 0;
            }
        }

        if (!currentItems.isEmpty()) {
            rows.add(new FlowRow(currentItems, currentHeight));
        }

        return rows;
    }

    private List<UIElement> resolveChildren(UIContainer container) {
        List<UIElement> children = container.getChildren();

        List<UIElement> ordered = new ArrayList<>(Collections.nCopies(children.size(), null));

        for (UIElement child : children) {
            LayoutConstraints constraints = container.getConstraints(child);

            if (constraints == null) {
                continue;
            }

            ListConstraints listConstraints = (ListConstraints) constraints;
            int index = listConstraints.getIndex();

            if (index >= ordered.size()) {
                throw new IllegalArgumentException("List constraint exceeds the number of children");
            }

            if (ordered.get(index) != null) {
                throw new IllegalArgumentException("Multiple children cannot occupy the same index");
            }

            ordered.set(index, child);
        }

        int nextIndex = 0;

        for (UIElement child : children) {
            if (container.getConstraints(child) != null) {
                continue;
            }

            while (ordered.get(nextIndex) != null) {
                nextIndex++;
            }

            ordered.set(nextIndex, child);
            nextIndex++;
        }

        return ordered;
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

    private double calculateRowWidth(FlowRow row) {
        double width = 0;

        for (FlowItem item : row.items()) {
            width += item.width();
        }

        if (row.items().size() > 1) {
            width += horizontalGap * (row.items().size() - 1);
        }

        return width;
    }

    private double calculateAlignment(double availableSize, double childSize, CrossAlignment alignment) {
        return switch (alignment) {
            case START, STRETCH -> 0;
            case CENTER -> (availableSize - childSize) / 2.0;
            case END -> availableSize - childSize;
        };
    }

    @Override
    public Dimension getPreferredSize(UIContainer container) {
        Insets padding = container.getPadding();

        double availableWidth = Math.max(0,
                container.getWidth() - padding.left - padding.right);

        double availableHeight = Math.max(0,
                container.getHeight() - padding.top - padding.bottom);

        List<FlowRow> rows = createRows(
                container, availableWidth, availableHeight);

        double preferredWidth = 0;
        double preferredHeight = 0;

        for (FlowRow row : rows) {
            preferredWidth = Math.max(
                    preferredWidth, calculateRowWidth(row));

            preferredHeight += row.height();
        }

        if (rows.size() > 1) {
            preferredHeight += verticalGap * (rows.size() - 1);
        }

        return new Dimension(
                (int) Math.ceil(preferredWidth + padding.left + padding.right),
                (int) Math.ceil(preferredHeight + padding.top + padding.bottom));
    }


    @Override
    public boolean supportsConstraints(LayoutConstraints constraints) {
        return constraints == null || constraints instanceof ListConstraints;
    }
    
}
