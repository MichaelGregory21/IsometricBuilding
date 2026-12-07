package com.building.ui.component;

import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

import com.building.ui.UIElement;
import com.building.ui.input.UIInteractable;

public class UIButton extends UIElement implements UIInteractable{

    public enum UIButtonState {
        IDLE,
        HOVERED,
        PRESSED
    }

    private final BufferedImage idleImage;
    private final BufferedImage hoveredImage;
    private final BufferedImage pressedImage;

    private UIButtonState state = UIButtonState.IDLE;

    private boolean hovered;
    private boolean mousePressed;
    
    private final Runnable action;

    public UIButton(BufferedImage idleImage, BufferedImage hoveredImage, BufferedImage pressedImage, Runnable action) {
        this.idleImage = idleImage;
        this.hoveredImage = hoveredImage;
        this.pressedImage = pressedImage;
        this.action = action;
    }

    private void updateState() {
        if (mousePressed && hovered) {
            state = UIButtonState.PRESSED;
        }
        else if (hovered) {
            state = UIButtonState.HOVERED;
        }
        else {
            state = UIButtonState.IDLE;
        }
    }

    private final BufferedImage getCurrentImage() {
        switch (state) {
            case IDLE:
                return idleImage;
            case HOVERED:
                return hoveredImage;
            case PRESSED:
                return pressedImage;
            default:
                throw new IllegalStateException("Unexpected button state: " + state);
        }
    }

    @Override
    public Dimension getPreferredSize() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getPreferredSize'");
    }

    @Override
    public void render(Graphics2D graphics) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'render'");
    }
    
}
