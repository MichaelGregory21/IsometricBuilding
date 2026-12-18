package com.building.ui.window;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.geom.Point2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;

import javax.imageio.ImageIO;

import com.building.rendering.ImageUtils;
import com.building.ui.container.UIContainer;
import com.building.ui.container.UIPanel;
import com.building.ui.layout.SizeSpec;
import com.building.ui.layout.constraints.BorderConstraints;
import com.building.ui.layout.layouts.BorderLayout;
import com.building.ui.style.UIRenderable;
import com.building.ui.style.backgrounds.UIBackground;
import com.building.ui.style.backgrounds.UINinePanelBackground;

public class UIWindow extends UIContainer implements UIRenderable {

    public final class UIWindowDefaults {

        public static UIBackground createWindowBackground() {
            return createBackground("/assets/window texture.png", new Insets(4, 4, 4, 12), 5.0);
        }

        public static UIBackground createTitleBackground() {
            return createBackground("/assets/titlebar_texture.png", new Insets(0, 1, 5, 1), 1.0);
        } 

        private static UIBackground createBackground(String resourcePath, Insets insets, double scale) {
            try(InputStream stream = UIWindowDefaults.class.getResourceAsStream(resourcePath)) {
                if (stream == null) {
                    throw new IllegalStateException("Missing UI resource");
                }
                BufferedImage image = ImageIO.read(stream);
                image = ImageUtils.scale(image, scale);

                Insets scaledInsets = new Insets((int) Math.ceil(insets.top * scale), 
                                                 (int) Math.ceil(insets.left * scale), 
                                                 (int) Math.ceil(insets.bottom * scale), 
                                                 (int) Math.ceil(insets.right * scale));
                return new UINinePanelBackground(image, scaledInsets);
            } catch (IOException e) {
                throw new ExceptionInInitializerError(e);
            }
        }
    }

    public enum ResizeDirection {
        NONE,
        RIGHT,
        BOTTOM,
        LEFT,
        BOTTOM_LEFT,
        BOTTOM_RIGHT
    }

    private boolean resizable = true; 
    private ResizeDirection resizeDirection = ResizeDirection.NONE;
    private Point2D resizeStart = null;
    private double initialX;
    private double initialY;
    private double initialWidth;
    private double initialHeight;

    private final UITitleBar titleBar;
    private final UIPanel contentPanel;
    private final UIWindowBorder leftBorder;
    private final UIWindowBorder rightBorder;
    private final UIWindowBorder bottomBorder;
    
    private boolean draggable = true;
    private boolean closable = true;
    private boolean focused;
    
    private Dimension minimumSize = new Dimension(100, 100);
    private Dimension maximumSize;

    public UIWindow(String title) {
        titleBar = new UITitleBar(this, title);
        contentPanel = new UIPanel();

        contentPanel.setBackground(UIWindowDefaults.createWindowBackground());
        contentPanel.setSpec(SizeSpec.fill());
        titleBar.setBackground(UIWindowDefaults.createTitleBackground());

        leftBorder = new UIWindowBorder(this, BorderLayout.Region.WEST, Color.GRAY);
        rightBorder = new UIWindowBorder(this, BorderLayout.Region.EAST, Color.GRAY);
        bottomBorder = new UIWindowBorder(this, BorderLayout.Region.SOUTH, Color.GRAY);

        setLayout(new BorderLayout());

        add(titleBar, new BorderConstraints(BorderLayout.Region.NORTH));
        add(leftBorder, new BorderConstraints(BorderLayout.Region.WEST));
        add(rightBorder, new BorderConstraints(BorderLayout.Region.EAST));
        add(bottomBorder, new BorderConstraints(BorderLayout.Region.SOUTH));
        add(contentPanel, new BorderConstraints(BorderLayout.Region.CENTER));

        titleBar.setOnClose(this::close);
    }

    public UITitleBar getTitleBar() {
        return titleBar;
    }

    public UIPanel getContentPanel() {
        return contentPanel;
    }

    public void setTitle(String title) {
        titleBar.setTitle(title);
    }

    public void close() {
        if (closable) {
            setVisible(false);
        }
    }

    public void open() {
        setVisible(true);
        setEnabled(true);
    }

    public boolean isDraggable() {
        return draggable;
    }

    public void setDraggable(boolean draggable) {
        this.draggable = draggable;
    }

    public boolean isResizable() {
        return resizable;
    }

    public void setResizable(boolean resizable) {
        this.resizable = resizable;
    }

    public boolean isClosable() {
        return closable;
    }

    public void setClosable(boolean closable) {
        this.closable = closable;
    }

    public boolean isFocused() {
        return focused;
    }

    public void setFocused(boolean focused) {
        this.focused = focused;
    }

    public Dimension getMinimumSize() {
        return new Dimension(minimumSize);
    }

    public void setMinimumSize(Dimension minimumSize) {
        if (minimumSize == null || minimumSize.width < 0 || minimumSize.height < 0) {
            throw new IllegalArgumentException("Invalid minimum size");
        }

        this.minimumSize = new Dimension(minimumSize);
        setBounds(getX(), getY(), getWidth(), getHeight());
    }

    public void setMaximumSize(Dimension maximumSize) {
        if (maximumSize != null && maximumSize.width < minimumSize.width || maximumSize.height < minimumSize.height) {
            throw new IllegalArgumentException("Maximum size cannot be smaller than minimum size");
        }
        this.maximumSize = maximumSize == null ? null : new Dimension(maximumSize);

    }


    public boolean beginResize(ResizeDirection direction, Point2D rootPosition) {
        if (!resizable || direction == ResizeDirection.NONE) {
            return false;
        }

        resizeDirection = direction;
        resizeStart = rootPosition;

        initialX = getX();
        initialY = getY();

        initialWidth = getWidth();
        initialHeight = getHeight();

        return true;
    }

    public void updateResize(Point2D rootPosition) {
        if (resizeDirection == ResizeDirection.NONE) {
            return;
        }

        double dx = rootPosition.getX() - resizeStart.getX();
        double dy = rootPosition.getY() - resizeStart.getY();

        double x = initialX;
        double y = initialY;
        double width = initialWidth;
        double height = initialHeight;

        switch (resizeDirection) {
            case LEFT, BOTTOM_LEFT -> {
                width = Math.max(getMinimumSize().width, initialWidth - dx);
                x = initialX + initialWidth - width;
            }
            case RIGHT, BOTTOM_RIGHT -> {
                width = initialWidth + dx;
            }
            default -> {}
        }

        switch (resizeDirection) {
            case BOTTOM, BOTTOM_LEFT, BOTTOM_RIGHT -> {
                height = initialHeight + dy;
            }
            default -> {}
        }
        setBounds(x, y, width, height);
    }

    public void endResize() {
        resizeDirection = ResizeDirection.NONE;
        resizeStart = null;
    }

    @Override
    public boolean setBounds(double x, double y, double width, double height) {
        width = Math.max(width, minimumSize.width);
        height = Math.max(height, minimumSize.height);

        if (maximumSize != null) {
            width = Math.min(width, maximumSize.width);
            height = Math.min(height, maximumSize.height);
        }

        return super.setBounds(x, y, width, height);
    }

    @Override
    public void render(Graphics2D graphics) {

    }
    
}
