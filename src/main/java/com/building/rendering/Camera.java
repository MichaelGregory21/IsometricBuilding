package com.building.rendering;

import java.awt.geom.Point2D;

public class Camera {
    private double x;
    private double y;

    public void move(double dx, double dy) {
        x += dx;
        y += dy;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public Point2D getPosition() {
        return new Point2D.Double(x, y);
    }
}
