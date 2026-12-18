package com.building.ui;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Insets;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.util.function.DoubleConsumer;

import com.building.ui.container.UIContainer;
import com.building.ui.layout.SizeSpec;
import com.building.ui.style.backgrounds.UIBackground;
import com.building.ui.style.backgrounds.UIColorBackground;

public abstract class UIElement {
    
    private boolean visible = true;
    private boolean enabled = true;

    private SizeSpec widthSpec = SizeSpec.preferred();
    private SizeSpec heightSpec = SizeSpec.preferred();

    private Rectangle2D.Double bounds = new Rectangle2D.Double(0, 0, 0, 0);

    private UIContainer parent;

    private Insets padding = new Insets(0, 0, 0, 0);

    private DoubleConsumer updateCallback;

    private UIBackground background;

    // -------------------------------------------------------------
    // POSITIONING AND SIZING
    // -------------------------------------------------------------

    public boolean setBounds(double x, double y, double width, double height) {
        if (width < 0 || height < 0) {
            throw new IllegalArgumentException("Width and height must be non-negative");
        }
        boolean sizeChanged = bounds.width != width || bounds.height != height;
        bounds.setRect(x, y, width, height);
        if (sizeChanged) {
            updateBackgroundSize();
        }
        return sizeChanged;
    }

    public Rectangle2D getBounds() {
        return (Rectangle2D) bounds.clone();
    }

    public boolean setX(double x) {
        return setPosition(x, getY());
    }

    public boolean setY(double y) {
        return setPosition(getX(), y);
    }

    public boolean setPosition(double x, double y) {
        return setBounds(x, y, getWidth(), getHeight());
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

    public Point2D getPosition() {
        return new Point2D.Double(bounds.getX(), bounds.getY());
    }

    public boolean setWidth(double width) {
        return setBounds(getX(), getY(), width, getHeight());
    }

    public boolean setHeight(double height) {
        return setBounds(getX(), getY(), getWidth(), height);
    }

    public double getWidth() {
        return bounds.width;
    }

    public double getHeight() {
        return bounds.height;
    }

    public void setWidthSpec(SizeSpec widthSpec) {
        this.widthSpec = widthSpec;
        invalidatePreferredSize();
    }

    public void setHeightSpec(SizeSpec heightSpec) {
        this.heightSpec = heightSpec;
        invalidatePreferredSize();
    }

    public void setSpec(SizeSpec spec) {
        this.widthSpec = spec;
        this.heightSpec = spec;
        invalidatePreferredSize();
    }

    public SizeSpec getWidthSpec() {
        return widthSpec;
    }

    public SizeSpec getHeightSpec() {
        return heightSpec;
    } 

    protected void invalidatePreferredSize() {
        if (parent != null) {
            parent.invalidateLayout();
        }
    }

    // -------------------------------------------------------------
    // VISUALS
    // -------------------------------------------------------------

    public void setBackground(UIBackground background) {
        this.background = background;
        updateBackgroundSize();
    }

    public void setBackground(Color color) {
        setBackground(new UIColorBackground(color));
    }

    public boolean hasBackground() {
        return background != null;
    }

    public UIBackground getBackground() {
        return background;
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

    public boolean setPadding(Insets padding) {
        if (padding.bottom < 0 || padding.top < 0 || padding.left < 0 || padding.right < 0) {
            throw new IllegalArgumentException("Padding must be non-negative");
        }
        boolean paddingChanged = this.padding.top != padding.top || 
                                 this.padding.bottom != padding.bottom ||
                                 this.padding.right != padding.right ||
                                 this.padding.left != padding.left;
        this.padding = (Insets) padding.clone();
        if (paddingChanged) {
            invalidatePreferredSize();
        }
        return paddingChanged;
    }

    public Insets getPadding() {
        return (Insets) padding.clone();
    }

    private void updateBackgroundSize() {
        if (background != null) {
            background.resize((int) getWidth(), (int) getHeight());
            setPadding(background.getBorders());
        }
    }

    public abstract Dimension getPreferredSize(); 

    // -------------------------------------------------------------
    // HEIRARCHY AND UPDATING
    // -------------------------------------------------------------

    public void setParent(UIContainer parent) {
        this.parent = parent;
    }

    public UIContainer getParent() {
        return parent;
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

    public void delete() {
        if (parent != null) {
            parent.remove(this);
        }
    }
}
