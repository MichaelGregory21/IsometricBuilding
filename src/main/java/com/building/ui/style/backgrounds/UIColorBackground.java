package com.building.ui.style.backgrounds;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Insets;

public class UIColorBackground extends UIBackground {

    private Color color; 
    private int width;
    private int height;

    public UIColorBackground(Color color) {
        this.color = color;
    }

    public void setColor(Color color) {
        this.color = color;
    }

    public Color getColor() {
        return color;
    }

    @Override
    public void resize(int width, int height) {
        this.width = width;
        this.height = height;
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(0,0);
    }

    @Override
    public void render(Graphics2D graphics) {
        graphics.setColor(color);
        graphics.fillRect(0, 0, width, height);
    }

    @Override
    public Insets getBorders() {
        return new Insets(0, 0, 0, 0);
    }
    
}
