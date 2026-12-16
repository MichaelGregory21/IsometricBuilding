package com.building.ui.window;

import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.geom.Point2D;

import com.building.ui.container.UIContainer;
import com.building.ui.input.UIInteractable;
import com.building.ui.style.UIRenderable;

public class UIWindow extends UIContainer implements UIInteractable, UIRenderable {

    private String title;
    
    private boolean draggable = false;
    private boolean resizable = false; 
    private boolean closable = false;

    private boolean focused;
    
    private Dimension minimumSize;
    private Dimension maximumSize;

    public UIWindow() {

    }

    public UIWindow(String title) {
        this.title = title;
    }

    @Override
    public void render(Graphics2D graphics) {
        // TODO Auto-generated method stub
    }

    public void close() {
        setEnabled(false);
    }

    @Override
    public void onMouse1Pressed(Point2D point) {

    }

    @Override
    public void onMouse1Released(Point2D point) {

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

    }
    
}
