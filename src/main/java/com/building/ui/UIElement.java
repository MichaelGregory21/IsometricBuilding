package com.building.ui;

import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.util.function.DoubleConsumer;

import com.building.ui.container.UIContainer;
import com.building.ui.layout.SizeSpec;

public abstract class UIElement {
    
    private boolean visible = true;
    private boolean enabled = true;

    private SizeSpec widthSpec;
    private SizeSpec heightSpec;

    private Rectangle2D.Double bounds = new Rectangle2D.Double(0, 0, 0, 0);

    private UIContainer parent;

    private Insets padding = new Insets(0, 0, 0, 0);

    private DoubleConsumer updateCallback;

    public void setBounds(double x, double y, double width, double height) {
        if (width < 0 || height < 0) {
            throw new IllegalArgumentException("Width and height must be non-negative");
        }
        bounds.setRect(x, y, width, height);
    }

    public void setX(double x) {
        bounds.x = x;
    }

    public void setY(double y) {
        bounds.y = y;
    }

    public void setPosition(double x, double y) {
        bounds.x = x;
        bounds.y = y;
    }

    public void setPosition(Point2D point) {
        setPosition(point.getX(), point.getY());
    }

    public double getX() {
        return bounds.getX();
    }

    public double getY() {
        return bounds.getY();
    }

    public void setWidth(double width) {
        bounds.width = width;
    }

    public void setHeight(double height) {
        bounds.height = height;
    }

    public double getWidth() {
        return bounds.width;
    }

    public double getHeight() {
        return bounds.height;
    }

    public void setWidthSpec(SizeSpec widthSpec) {
        this.widthSpec = widthSpec;
    }

    public SizeSpec getWidthSpec() {
        return widthSpec;
    }

    public void setHeightSpec(SizeSpec heightSpec) {
        this.heightSpec = heightSpec;
    }

    public SizeSpec getHeightSpec() {
        return heightSpec;
    }

    public void setVisible(boolean visible) {
        this.visible = visible;
    }

    public boolean isVisible() {
        return visible;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setPadding(Insets padding) {
        this.padding = (Insets) padding.clone();
    }

    public Insets getPadding() {
        return (Insets) padding.clone();
    }

    public void setParent(UIContainer parent) {
        this.parent = parent;
    }

    public UIContainer getParent() {
        return parent;
    }

    public Rectangle2D getBounds() {
        return (Rectangle2D) bounds.clone();
    }

    public void setUpdateCallback(DoubleConsumer updateCallback) {
        this.updateCallback = updateCallback;
    }

    public void update(double deltaTime) {
        if (updateCallback != null) {
            updateCallback.accept(deltaTime);
        }
    }

    public boolean updatable() {
        return updateCallback != null;
    }

    protected void invalidatePreferredSize() {
        if (parent != null) {
            parent.invalidateLayout();
        }
    }

    public abstract Dimension getPreferredSize();  
    
    public abstract void render(Graphics2D graphics);
}
