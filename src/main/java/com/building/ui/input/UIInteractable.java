package com.building.ui.input;

import java.awt.geom.Point2D;

public interface UIInteractable {
    void onMouse1Pressed(Point2D point);
    void onMouse1Released(Point2D point);
    void onMouse1Clicked(Point2D point);
    void onMouse2Pressed(Point2D point);
    void onMouse2Released(Point2D point);
    void onMouse2Clicked(Point2D point);
    void onMouse3Pressed(Point2D point);
    void onMouse3Released(Point2D point);
    void onMouse3Clicked(Point2D point);
    void onPointerExit(Point2D localPosition);
    void onPointerEnter(Point2D localPosition);
    void onPointerMove(Point2D localPosition);
}
