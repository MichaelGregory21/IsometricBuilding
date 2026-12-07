package com.building.ui.container;

import java.awt.Dimension;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.building.ui.UIElement;
import com.building.ui.layout.UILayout;
import com.building.ui.layout.constraints.LayoutConstraints;

public abstract class UIContainer extends UIElement {

    private final List<UIElement> children = new ArrayList<>();
    private UILayout layout;
    private boolean layoutDirty = true;
    private boolean clippingChildren = false;

    public void add(UIElement child, LayoutConstraints constraints) {
        if (child.getParent() != null) {
            throw new IllegalArgumentException("Child already has a parent");
        }
        if (!layout.supportsConstraints(constraints)) {
            throw new IllegalArgumentException("Layout does not support the provided constraints");
        }
        children.add(child);
        child.setParent(this);
    }

    public void remove(UIElement child) {
        if (children.remove(child)) {
            child.setParent(null);
        }
    }

    public void setLayout(UILayout layout) {
        this.layout = layout;
    }

    public List<UIElement> getChildren() {
        return Collections.unmodifiableList(children);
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
    }

    public void invalidateLayout() {
        layoutDirty = true;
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
    public abstract void render(Graphics2D graphics);

    
}
