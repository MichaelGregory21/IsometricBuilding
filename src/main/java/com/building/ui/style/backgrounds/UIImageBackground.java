package com.building.ui.style.backgrounds;

import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.image.BufferedImage;

public class UIImageBackground extends UIBackground {
    protected final BufferedImage sourceImage;
    protected BufferedImage image;
    
    public UIImageBackground(BufferedImage image) {
        sourceImage = image;
        this.image = image;
    }

    public BufferedImage getImage() {
        return image;
    }

    public void resize(int width, int height) {
        BufferedImage resized = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = resized.createGraphics();
        graphics.drawImage(sourceImage, 0, 0, width, height, null);
        graphics.dispose();
        image = resized;
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(sourceImage.getWidth(), sourceImage.getHeight());
    }

    @Override
    public void render(Graphics2D graphics) {
        graphics.drawImage(image, 0, 0, null);
    }

    @Override 
    public Insets getBorders() {
        return new Insets(0, 0, 0, 0);
    }
}
