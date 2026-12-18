package com.building.ui.window;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.geom.Point2D;

import com.building.ui.UIElement;
import com.building.ui.input.UIInteractable;
import com.building.ui.layout.layouts.BorderLayout;

public class UIWindowBorder extends UIElement implements UIInteractable {

    private static final int THICKNESS = 6;

    private final UIWindow window;
    private final BorderLayout.Region region;

    private Point2D resizeStart;
    private double initialBorderX;
    private double initialBorderY;

    public UIWindowBorder(UIWindow window, BorderLayout.Region region, Color color) {
        if (window == null || region == null) {
            throw new IllegalArgumentException("Window and region cannot be null");
        }
        if (region != BorderLayout.Region.WEST &&
            region != BorderLayout.Region.EAST &&
            region != BorderLayout.Region.SOUTH
        ) {
            throw new IllegalArgumentException("Invalid window border region");
        }
        this.window = window;
        this.region = region;

        setBackground(color);
    }

    @Override
    public void onMouse1Pressed(Point2D point) {
        if (!window.isResizable()) {
            return;
        }

        UIWindow.ResizeDirection direction = switch (region) {
            case WEST -> UIWindow.ResizeDirection.LEFT;
            case EAST -> UIWindow.ResizeDirection.RIGHT;
            case SOUTH -> {
                if (point.getX() <= THICKNESS) {
                    yield UIWindow.ResizeDirection.BOTTOM_LEFT;
                }
                if (point.getX() >= getWidth() - THICKNESS) {
                    yield UIWindow.ResizeDirection.BOTTOM_RIGHT;
                }
                yield UIWindow.ResizeDirection.BOTTOM;
            }
            default -> UIWindow.ResizeDirection.NONE;
        };

        if (direction == UIWindow.ResizeDirection.NONE) {
            return;
        }

        initialBorderX = window.getX() + getX();
        initialBorderY = window.getY() + getY();

        resizeStart = new Point2D.Double(
            initialBorderX + point.getX(),
            initialBorderY + point.getY()
        );

        window.beginResize(direction, resizeStart);
    }


    @Override
    public void onMouse1Released(Point2D point) {
        resizeStart = null;
        window.endResize();
    }

    @Override
    public void onMouse1Clicked(Point2D point) {

    }

    @Override
    public void onMouse2Pressed(Point2D point) {

    }

    @Override
    public void onMouse2Released(Point2D point) {

    }

    @Override
    public void onMouse2Clicked(Point2D point) {

    }

    @Override
    public void onMouse3Pressed(Point2D point) {

    }

    @Override
    public void onMouse3Released(Point2D point) {

    }

    @Override
    public void onMouse3Clicked(Point2D point) {

    }

    @Override
    public void onPointerExit(Point2D localPosition) {

    }

    @Override
    public void onPointerEnter(Point2D localPosition) {

    }

    @Override
    public void onPointerMove(Point2D localPosition) {
        if (resizeStart == null) {
            return;
        }

        double currentBorderX = window.getX() + getX();
        double currentBorderY = window.getY() + getY();

        double borderMovementX = currentBorderX - initialBorderX;
        double borderMovementY = currentBorderY - initialBorderY;

        Point2D currentRootPosition = new Point2D.Double(
            resizeStart.getX() + borderMovementX
                + localPosition.getX() - (resizeStart.getX() - initialBorderX),
            resizeStart.getY() + borderMovementY
                + localPosition.getY() - (resizeStart.getY() - initialBorderY)
        );

        window.updateResize(currentRootPosition);
    }


    @Override
    public Dimension getPreferredSize() {
        return switch (region) {
            case WEST, EAST -> new Dimension(THICKNESS, 0);
            case SOUTH -> new Dimension(0, THICKNESS);
            default -> throw new IllegalArgumentException("Invalid border region");
        };
    }
    
}
