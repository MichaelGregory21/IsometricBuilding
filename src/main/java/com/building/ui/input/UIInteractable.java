package com.building.ui.input;

import java.awt.geom.Point2D;

public interface UIInteractable {
    default void onMouse1Pressed(Point2D point) {}
    default void onMouse1Released(Point2D point) {}
    default void onMouse1Clicked(Point2D point) {}
    default void onMouse2Pressed(Point2D point) {}
    default void onMouse2Released(Point2D point) {}
    default void onMouse2Clicked(Point2D point) {}
    default void onMouse3Pressed(Point2D point) {}
    default void onMouse3Released(Point2D point) {}
    default void onMouse3Clicked(Point2D point) {}
    default void onPointerExit(Point2D localPosition) {}
    default void onPointerEnter(Point2D localPosition) {}
    default void onPointerMove(Point2D localPosition) {}
}
