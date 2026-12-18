package com.building.ui.component;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.geom.Point2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import javax.imageio.ImageIO;

import com.building.rendering.ImageUtils;
import com.building.ui.container.UIContainer;
import com.building.ui.input.UIInteractable;
import com.building.ui.layout.constraints.LayoutConstraints;
import com.building.ui.style.UIRenderable;
import com.building.ui.style.backgrounds.UIBackground;
import com.building.ui.style.backgrounds.UIColorBackground;
import com.building.ui.style.backgrounds.UIImageBackground;
import com.building.ui.style.backgrounds.UINinePanelBackground;

public class UIButton extends UIContainer implements UIInteractable, UIRenderable {

    public enum State {
        IDLE,
        HOVERED,
        PRESSED
    }

    private UIBackground idleBackground;
    private UIBackground hoveredBackground;
    private UIBackground pressedBackground;

    private UIBackground currentBackground = idleBackground;

    private State state = State.IDLE;
    private boolean hovered;
    private boolean mousePressed;
    
    private Runnable action;

    public UIButton() {
        setDefaultImages();
        updateCurrentImage();
    }

    public UIButton(String text) {
        this(text, null);
    }

    public UIButton(String text, LayoutConstraints constraints) {
        this();
        add(new UILabel(text), constraints);
    }

    public void setIdleBackground(UIBackground background) {
        this.idleBackground = background;
    }

    public void setHoveredBackground(UIBackground background) {
        this.hoveredBackground = background;
    }

    public void setPressedBackground(UIBackground background) {
        this.pressedBackground = background;
    }

    @Override
    public void setBackground(Color color) {
        setIdleBackground(new UIColorBackground(color));
        setHoveredBackground(new UIColorBackground(color.brighter()));
        setPressedBackground(new UIColorBackground(color.darker()));
        updateCurrentImage();
    }

    public void setIdleImage(BufferedImage image) {
        setIdleBackground(image != null ? new UIImageBackground(image) : null);
        updateCurrentImage();
    }

    public void setHoveredImage(BufferedImage image) {
        setHoveredBackground(image != null ? new UIImageBackground(image) : null);
        updateCurrentImage();
    }

    public void setPressedImage(BufferedImage image) {
        setPressedBackground(image != null ? new UIImageBackground(image) : null);
        updateCurrentImage();
    }

    public State getState() {
        return state;
    }

    public void update(double deltaTime) {
        super.update(deltaTime);
        updateState();
    }

    public void updateCurrentImage() {
        currentBackground = switch (state) {
            case IDLE -> idleBackground;
            case HOVERED -> hoveredBackground != null ? hoveredBackground : idleBackground;
            case PRESSED -> pressedBackground != null ? pressedBackground : hoveredBackground != null ? hoveredBackground : idleBackground;
        };
        setBackground(currentBackground);
    }

    public void setAction(Runnable action) {
        this.action = action;
    }

    @Override
    public void onMouse1Pressed(Point2D point) {
        mousePressed = true;
    }

    @Override
    public void onMouse1Released(Point2D point) {
        boolean activate = mousePressed && hovered;
        mousePressed = false;
        if (activate && action != null) {
            action.run();
        }
    }

    @Override
    public void onMouse1Clicked(Point2D point) {}

    @Override
    public void onMouse2Pressed(Point2D point) {}

    @Override
    public void onMouse2Released(Point2D point) {}

    @Override
    public void onMouse2Clicked(Point2D point) {}

    @Override
    public void onMouse3Pressed(Point2D point) {}

    @Override
    public void onMouse3Released(Point2D point) {}

    @Override
    public void onMouse3Clicked(Point2D point) {}

    @Override
    public void onPointerExit(Point2D localPosition) {
        hovered = false;
        updateState();
    }

    @Override
    public void onPointerEnter(Point2D localPosition) {
        hovered = true;
        updateState();
    }

    @Override
    public void onPointerMove(Point2D localPosition) {}

    @Override
    public void render(Graphics2D graphics) {}

    private void updateState() {
        State newState;

        if (mousePressed && hovered) {
            newState = State.PRESSED;
        } else if (hovered) {
            newState = State.HOVERED;
        } else {
            newState = State.IDLE;
        }

        if (state != newState) {
            state = newState;
            updateCurrentImage();
        }
    }

    private void setDefaultImages() {
        BufferedImage sprite = null;
        try {
                sprite = ImageIO.read(getClass().getResourceAsStream("/assets/button_texture.png"));
            } catch (IOException e) {
                e.printStackTrace();
            }
        if (sprite != null) {
            double scale = 1.5;
            int frameWidth = 43;
            int height = 14;

            BufferedImage defaultIdleImage = sprite.getSubimage(0, 0, frameWidth, height);
            BufferedImage defaultHoveredImage = sprite.getSubimage(43, 0, frameWidth, height);
            BufferedImage defaultPressedImage = sprite.getSubimage(86, 0, frameWidth, height);

            defaultIdleImage = ImageUtils.scale(defaultIdleImage, scale);
            defaultHoveredImage = ImageUtils.scale(defaultHoveredImage, scale);
            defaultPressedImage = ImageUtils.scale(defaultPressedImage, scale);

            Insets borders = new Insets(
                (int) Math.ceil(1 * scale),
                (int) Math.ceil(2 * scale),
                (int) Math.ceil(4 * scale),
                (int) Math.ceil(2 * scale)
            );

            idleBackground = new UINinePanelBackground(defaultIdleImage, borders);
            hoveredBackground = new UINinePanelBackground(defaultHoveredImage, borders);
            pressedBackground = new UINinePanelBackground(defaultPressedImage, borders);
        } 
        
    }

    public UIBackground getIdleBackground() {
        return idleBackground;
    }

    public UIBackground getHoveredBackground() {
        return hoveredBackground;
    }

    public UIBackground getPressedBackground() {
        return pressedBackground;
    }
}
