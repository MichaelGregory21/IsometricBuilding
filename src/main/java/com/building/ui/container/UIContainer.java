package com.building.ui.container;

import java.awt.Dimension;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

import com.building.ui.UIElement;
import com.building.ui.layout.constraints.LayoutConstraints;
import com.building.ui.layout.layouts.UILayout;
import com.building.ui.layout.layouts.VerticalLayout;

public abstract class UIContainer extends UIElement {

    private final List<UIElement> children = new ArrayList<>();
    private final Map<UIElement, LayoutConstraints> childrenConstraints = new IdentityHashMap<>();
    
    private UILayout layout = new VerticalLayout(0);
    private boolean layoutDirty = true;
    private boolean clippingChildren = true;

    public void add(UIElement child, LayoutConstraints constraints) {
        if (layout == null) {
            throw new IllegalStateException("A layout must be assigned before adding children");
        }
        if (child.getParent() != null) {
            throw new IllegalArgumentException("Child already has a parent");
        }
        if (!layout.supportsConstraints(constraints)) {
            if (constraints == null) {
                throw new IllegalArgumentException("Layout does not support null constraint");
            }
            throw new IllegalArgumentException("Layout does not support the provided constraints");
        }
        children.add(child);
        childrenConstraints.put(child, constraints);
        child.setParent(this);
        invalidateLayout();
    }

    public void add(UIElement child) {
        add(child, null);
    }

    public void remove(UIElement child) {
        if (children.remove(child)) {
            child.setParent(null);
            invalidateLayout();
        }
    }

    public void setLayout(UILayout layout) {
        if (layout == null) {
            throw new IllegalArgumentException("Layout cannot be null");
        }
        if (this.layout != layout) {
            childrenConstraints.entrySet().removeIf(entry -> !layout.supportsConstraints(entry.getValue()));
        }
        this.layout = layout;
        invalidateLayout();
    }

    public List<UIElement> getChildren() {
        return Collections.unmodifiableList(children);
    }

    public LayoutConstraints getConstraints(UIElement child) {
        return childrenConstraints.get(child);
    }

    public void setConstraints(UIElement child, LayoutConstraints constraints) {
        if (!children.contains(child)) {
            throw new IllegalArgumentException("Element is not a child of this container");
        }
        if (!layout.supportsConstraints(constraints)) {
            throw new IllegalArgumentException("Layout does not support the provided constraints");
        }
        childrenConstraints.put(child, constraints);
        invalidateLayout();
    }

    public boolean isClippingChildren() {
        return clippingChildren;
    }

    public void setClippingChildren(boolean clippingChildren) {
        this.clippingChildren = clippingChildren;
    }

    public void arrange() {
        if (layoutDirty && layout != null) {
            layoutDirty = false;
            layout.arrange(this);
        }

        for (UIElement child : children) {
            if (child instanceof UIContainer container) {
                container.arrange();
            }
        }
    }

    public void invalidateLayout() {
        layoutDirty = true;
    }

    public boolean isLayoutDirty() {
        return layoutDirty;
    }

    public UILayout getLayout() {
        return layout;
    }

    public void forceArrange() {
        if (layout != null) {
            layout.arrange(this);
        }
    }

    @Override
    public Dimension getPreferredSize() {
        return layout != null ? layout.getPreferredSize(this) : new Dimension(0, 0);
    }

    @Override
    public boolean setBounds(double x, double y, double width, double height) {
        boolean sizeChanged = super.setBounds(x, y, width, height);
        if (sizeChanged) {
            invalidateLayout();
        }
        return sizeChanged;
    }

    @Override
    public boolean setPadding(Insets padding) {
        boolean paddingChanged = super.setPadding(padding);
        if (paddingChanged) {
            invalidateLayout();
        }
        return paddingChanged;
    }

    
}
