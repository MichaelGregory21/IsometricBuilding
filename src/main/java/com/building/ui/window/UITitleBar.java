package com.building.ui.window;

import java.awt.geom.Point2D;

import com.building.ui.component.UIButton;
import com.building.ui.component.UILabel;
import com.building.ui.container.UIContainer;
import com.building.ui.input.UIInteractable;
import com.building.ui.layout.constraints.BorderConstraints;
import com.building.ui.layout.layouts.BorderLayout;

public class UITitleBar extends UIContainer implements UIInteractable {

    private final UIWindow window;
    private Point2D dragStart;
    private Point2D windowStart;

    private final UILabel titleLabel;
    private final UIButton closeButton;

    private Runnable onClose;
    
    public UITitleBar(UIWindow window, String title) {
        this.window = window;

        this.titleLabel = new UILabel(title);
        this.closeButton = new UIButton("X");

        setLayout(new BorderLayout());
        add(titleLabel, new BorderConstraints(BorderLayout.Region.WEST));
        add(closeButton, new BorderConstraints(BorderLayout.Region.EAST));
        closeButton.setAction(() -> {
            if (onClose != null) {
                onClose.run();
            }
        });
    }

    public void setOnClose(Runnable onClose) {
        this.onClose = onClose;
    }

    public void setCloseButtonVisible(boolean visible) {
        closeButton.setVisible(visible);
    }

    public void setTitle(String title) {
        titleLabel.setText(title);
    }

    @Override
    public void onMouse1Pressed(Point2D point) {
        dragStart = toRootPosition(point);
        windowStart = new Point2D.Double(window.getX(), window.getY());
    }

    @Override
    public void onMouse1Released(Point2D point) {
        dragStart = null;
        windowStart = null;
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
        if (dragStart == null) {
            return;
        }

        Point2D currentPosition = toRootPosition(localPosition);

        double dx = currentPosition.getX() - dragStart.getX();
        double dy = currentPosition.getY() - dragStart.getY();

        window.setBounds(windowStart.getX() + dx, windowStart.getY() + dy, window.getWidth(), window.getHeight());
    }

    private Point2D toRootPosition(Point2D localPosition) {
        return new Point2D.Double(
            localPosition.getX() + window.getX() + getX(),
            localPosition.getY() + window.getY() + getY()
        );
    }
}