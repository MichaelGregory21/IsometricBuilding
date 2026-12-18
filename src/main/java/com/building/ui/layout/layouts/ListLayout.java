package com.building.ui.layout.layouts;

import java.awt.Dimension;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import com.building.ui.UIElement;
import com.building.ui.container.UIContainer;
import com.building.ui.layout.CrossAlignment;
import com.building.ui.layout.SizeSpec;
import com.building.ui.layout.constraints.LayoutConstraints;
import com.building.ui.layout.constraints.ListConstraints;

public abstract class ListLayout implements UILayout {

    private final int spacing;
    private final CrossAlignment crossAlignment;

    public ListLayout(int spacing, CrossAlignment crossAlignment) {
        if (spacing < 0) {
            throw new IllegalArgumentException("Spacing must be non-negative");
        }
        this.spacing = spacing;
        this.crossAlignment = crossAlignment;
    }

    public ListLayout(int spacing) {
        this(spacing, CrossAlignment.START);
    }

    @Override
    public void arrange(UIContainer container) {
        List<UIElement> children = resolveChildren(container);

        if (children.isEmpty()) {
            return;
        }

        Insets padding = container.getPadding();

        double availableWidth = Math.max(0, container.getWidth() - padding.left - padding.right);
        double availableHeight = Math.max(0, container.getHeight() - padding.top - padding.bottom);

        double availablePrimarySpace = isVertical() ? availableHeight : availableWidth;
        availablePrimarySpace -= spacing * Math.max(0, children.size() - 1);

        double[] sizes = calculateSizes(children, availablePrimarySpace);

        double position = isVertical() ? padding.top : padding.left;
        
        for (int i = 0; i < children.size(); i++) {
            UIElement child = children.get(i);

            double primarySize = sizes[i];

            double availableCrossSize = isVertical() ? availableWidth : availableHeight;

            double crossSize = calculateCrossSize(child, availableCrossSize, isVertical());
            double crossPosition = calculateCrossPosition(availableCrossSize, crossSize);

            double childWidth;
            double childHeight;
            double x;
            double y;

            if (isVertical()) {
                childWidth = crossSize;
                childHeight = primarySize;
                x = padding.left + crossPosition;
                y = position;
            } else {
                childWidth = primarySize;
                childHeight = crossSize;
                x = position;
                y = padding.top + crossPosition;
            }

            child.setBounds(x, y, childWidth, childHeight);
            position += primarySize + spacing;
        }
    }

    private double[] calculateSizes(List<UIElement> children, double availableSpace) {
        int count = children.size();
        double[] sizes = new double[count];

        List<Integer> fillIndices = new ArrayList<>();
        double allocated = 0;

        double totalProportion = 0;

        for (UIElement child : children) {
            SizeSpec spec = getPrimarySpec(child);

            if (spec.getType() == SizeSpec.Type.PROPORTIONAL) {
                totalProportion += spec.getValue();
            }
        }

        for (int i = 0; i < count; i++) {
            UIElement child = children.get(i);
            SizeSpec spec = getPrimarySpec(child);

            if (spec.getType() == SizeSpec.Type.FILL) {
                fillIndices.add(i);
                continue;
            }

            double requested = switch (spec.getType()) {

                case FIXED -> spec.getValue();

                case PREFERRED -> {
                    Dimension preferred = child.getPreferredSize();
                    Insets p = child.getPadding();

                    yield isVertical()
                            ? preferred.height + p.top + p.bottom
                            : preferred.width + p.left + p.right;
                }

                case PROPORTIONAL -> totalProportion > 0
                                ? availableSpace * spec.getValue() / totalProportion
                                : 0;

                default ->
                    throw new IllegalStateException(
                            "Unexpected size specification."
                    );
            };

            sizes[i] = clamp(
                    requested,
                    spec.getMinSize(),
                    spec.getMaxSize()
            );

            allocated += sizes[i];
        }

        double remaining = availableSpace - allocated;

        while (!fillIndices.isEmpty()) {
            double share = remaining / fillIndices.size();
            boolean constrained = false;

            Iterator<Integer> iterator = fillIndices.iterator();

            while (iterator.hasNext()) {
                int index = iterator.next();
                SizeSpec spec = getPrimarySpec(children.get(index));

                if (share < spec.getMinSize()) {
                    sizes[index] = spec.getMinSize();
                    remaining -= sizes[index];
                    iterator.remove();
                    constrained = true;
                } else if (share > spec.getMaxSize()) {
                    sizes[index] = spec.getMaxSize();
                    remaining -= sizes[index];
                    iterator.remove();
                    constrained = true;
                }
            }

            if (!constrained) {
                for (int index : fillIndices) {
                    sizes[index] = share;
                }

                break;
            }
        }

        return sizes;
    }


    @Override
    public Dimension getPreferredSize(UIContainer container) {
        int width = 0;
        int height = 0;

        List<UIElement> children = container.getChildren();

        for (UIElement child : children) {
            Dimension preferred = child.getPreferredSize();
            Insets childPadding = child.getPadding();

            int childWidth = preferred.width
                    + childPadding.left + childPadding.right;

            int childHeight = preferred.height
                    + childPadding.top + childPadding.bottom;

            if (isVertical()) {
                width = Math.max(width, childWidth);
                height += childHeight;
            } else {
                width += childWidth;
                height = Math.max(height, childHeight);
            }
        }

        if (children.size() > 1) {
            if (isVertical()) {
                height += spacing * (children.size() - 1);
            } else {
                width += spacing * (children.size() - 1);
            }
        }

        Insets padding = container.getPadding();

        width += padding.left + padding.right;
        height += padding.top + padding.bottom;

        return new Dimension(width, height);
    }

    @Override
    public boolean supportsConstraints(LayoutConstraints constraints) {
        return constraints == null || constraints instanceof ListConstraints;
    }

// --------------------------------------------------------------------------
// Helper Methods
// --------------------------------------------------------------------------

    protected abstract SizeSpec getPrimarySpec(UIElement child);

    protected abstract boolean isVertical();

    private double clamp(double value, double minSize, double maxSize) {
        return Math.max(minSize, Math.min(maxSize, value));
    }

    private double calculateCrossPosition(double availableSize, double childSize) {
        return switch (crossAlignment) {
            case START -> 0;
            case CENTER -> (availableSize - childSize) / 2.0;
            case END -> availableSize - childSize;
            case STRETCH -> 0;
        };
    }

    private double calculateCrossSize(UIElement child, double availableSize, boolean vertical) {
        Insets padding = child.getPadding();
        Dimension preferred = child.getPreferredSize();

        double availableCrossSize = vertical
                ? availableSize - padding.left - padding.right
                : availableSize - padding.top - padding.bottom;

        if (crossAlignment == CrossAlignment.STRETCH) {
            return Math.max(0, availableCrossSize);
        } else {
            double preferredCrossSize = vertical
                    ? preferred.width + padding.left + padding.right
                    : preferred.height + padding.top + padding.bottom;

            return Math.min(preferredCrossSize, availableCrossSize);
        }
    }

    private List<UIElement> resolveChildren(UIContainer container) {
        List<UIElement> children = container.getChildren();

        List<UIElement> ordered = new ArrayList<>(java.util.Collections.nCopies(children.size(), null));

        for (UIElement child : children) {
            LayoutConstraints constraints = container.getConstraints(child);

            if (constraints == null) {
                continue;
            }

            ListConstraints listConstraints = (ListConstraints) constraints;
            int index = listConstraints.getIndex();

            if (index >= ordered.size()) {
                throw new IllegalArgumentException("List constraint index exceeds the number of children");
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
    
}
