package com.building.rendering;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;

public final class ImageUtils {

    private ImageUtils() {}

    public static BufferedImage scale(BufferedImage source, double scale) {
        int width = (int) Math.round(source.getWidth() * scale);
        int height = (int) Math.round(source.getHeight() * scale);

        BufferedImage scaled = new BufferedImage(
            width, height, BufferedImage.TYPE_INT_ARGB
        );

        Graphics2D graphics = scaled.createGraphics();
        graphics.setRenderingHint(
            RenderingHints.KEY_INTERPOLATION,
            RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR
        );

        graphics.drawImage(source, 0, 0, width, height, null);
        graphics.dispose();

        return scaled;
    }
    
}
