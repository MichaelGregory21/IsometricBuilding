package com.building.ui.style.backgrounds;

import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.image.BufferedImage;

public class UINinePanelBackground extends UIBackground {

    public enum ResizeMode {
        STRETCH,
        TILE
    }

    public enum Region {
        TOP_LEFT,
        TOP,
        TOP_RIGHT,
        RIGHT,
        BOTTOM_RIGHT,
        BOTTOM,
        BOTTOM_LEFT,
        LEFT,
        CENTER
    }

    public record RegionResizeMode(ResizeMode horizontal, ResizeMode vertical) {
        
        public static RegionResizeMode TILE = new RegionResizeMode(ResizeMode.TILE, ResizeMode.TILE);
        public static RegionResizeMode STRETCH = new RegionResizeMode(ResizeMode.STRETCH, ResizeMode.STRETCH);
        public static RegionResizeMode HORIZONTAL_TILE = new RegionResizeMode(ResizeMode.TILE, ResizeMode.STRETCH);
        public static RegionResizeMode VERTICAL_TILE = new RegionResizeMode(ResizeMode.STRETCH, ResizeMode.TILE);
        public RegionResizeMode {
            if (horizontal == null || vertical == null) {
                throw new IllegalArgumentException("Resize mode cannot be null");
            }
        }
    }

    private final BufferedImage sourceImage;
    private final Insets borders;

    private RegionResizeMode[][] resizeModes;

    private BufferedImage image;

    public static RegionResizeMode[][] BASIC_TILE = {
            {RegionResizeMode.STRETCH, RegionResizeMode.HORIZONTAL_TILE, RegionResizeMode.STRETCH},
            {RegionResizeMode.VERTICAL_TILE, RegionResizeMode.TILE, RegionResizeMode.VERTICAL_TILE},
            {RegionResizeMode.STRETCH, RegionResizeMode.HORIZONTAL_TILE, RegionResizeMode.STRETCH}
            };

        public static RegionResizeMode[][] BASIC_STRETCH = {
                {RegionResizeMode.STRETCH, RegionResizeMode.STRETCH, RegionResizeMode.STRETCH},
                {RegionResizeMode.STRETCH, RegionResizeMode.STRETCH, RegionResizeMode.STRETCH},
                {RegionResizeMode.STRETCH, RegionResizeMode.STRETCH, RegionResizeMode.STRETCH}
            };

        public static RegionResizeMode[][] BASIC_HORIZONTAL_TILE = {
                {RegionResizeMode.STRETCH, RegionResizeMode.HORIZONTAL_TILE, RegionResizeMode.STRETCH},
                {RegionResizeMode.STRETCH, RegionResizeMode.HORIZONTAL_TILE, RegionResizeMode.STRETCH},
                {RegionResizeMode.STRETCH, RegionResizeMode.HORIZONTAL_TILE, RegionResizeMode.STRETCH}
            };

        public static RegionResizeMode[][] BASIC_VERTICAL_TILE = {
                {RegionResizeMode.STRETCH, RegionResizeMode.STRETCH, RegionResizeMode.STRETCH},
                {RegionResizeMode.VERTICAL_TILE, RegionResizeMode.VERTICAL_TILE, RegionResizeMode.VERTICAL_TILE},
                {RegionResizeMode.STRETCH, RegionResizeMode.STRETCH, RegionResizeMode.STRETCH}
            };

    public UINinePanelBackground(BufferedImage image, Insets borders) {
        this(image, borders, UINinePanelBackground.BASIC_TILE);
    }

    public UINinePanelBackground(BufferedImage image, Insets borders, RegionResizeMode[][] resizeModes) {
        if (image == null) {
            throw new IllegalArgumentException("Image cannot be null");
        }
        if (borders == null) {
            throw new IllegalArgumentException("Borders cannot be null");
        }
        if (borders.top < 0 || borders.left < 0 || borders.bottom < 0 || borders.right < 0) {
            throw new IllegalArgumentException("Border dimensions must be non-negative");
        }
        if (borders.left + borders.right >= image.getWidth() || borders.top + borders.bottom >= image.getHeight()) {
            throw new IllegalArgumentException("Border dimensions must leave a non-empty center region");
        }
        this.sourceImage = image;
        this.borders = (Insets) borders.clone();
        this.resizeModes = copyRegionResizeModes(resizeModes);
    }

    @Override
    public void resize(int width, int height) {
        if (width <= 0 || height <= 0) {
            image = null;
            return;
        }

        int srcLeft = borders.left;
        int srcRight = borders.right;
        int srcTop = borders.top;
        int srcBottom = borders.bottom;

        int srcCenterWidth = sourceImage.getWidth() - srcLeft - srcRight;
        int srcCenterHeight = sourceImage.getHeight() - srcTop - srcBottom;

        int dstLeft = srcLeft;
        int dstRight = srcRight;
        int dstTop = srcTop;
        int dstBottom = srcBottom;

        // Shrink horizontal borders proportionally when necessary.
        if (dstLeft + dstRight > width) {
            double scale = (double) width / (dstLeft + dstRight);

            dstLeft = (int) Math.round(dstLeft * scale);
            dstRight = width - dstLeft;
        }

        // Shrink vertical borders proportionally when necessary.
        if (dstTop + dstBottom > height) {
            double scale = (double) height / (dstTop + dstBottom);

            dstTop = (int) Math.round(dstTop * scale);
            dstBottom = height - dstTop;
        }

        int dstCenterWidth = width - dstLeft - dstRight;
        int dstCenterHeight = height - dstTop - dstBottom;

        image = new BufferedImage(
            width, height, BufferedImage.TYPE_INT_ARGB
        );

        Graphics2D g = image.createGraphics();

        int[] srcX = { 0, srcLeft, srcLeft + srcCenterWidth };
        int[] srcY = { 0, srcTop, srcTop + srcCenterHeight };

        int[] srcWidths = { srcLeft, srcCenterWidth, srcRight };
        int[] srcHeights = { srcTop, srcCenterHeight, srcBottom };

        int[] dstX = { 0, dstLeft, dstLeft + dstCenterWidth };
        int[] dstY = { 0, dstTop, dstTop + dstCenterHeight };

        int[] dstWidths = { dstLeft, dstCenterWidth, dstRight };
        int[] dstHeights = { dstTop, dstCenterHeight, dstBottom };

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                RegionResizeMode mode = resizeModes[row][col];

                drawRegion(
                    g,
                    dstX[col], dstY[row],
                    dstWidths[col], dstHeights[row],
                    srcX[col], srcY[row],
                    srcWidths[col], srcHeights[row],
                    mode.horizontal(), mode.vertical()
                );
            }
        }

        

        g.dispose();
    }   

    private void drawRegion(
            Graphics2D g,
            int dx, int dy, int dw, int dh,
            int sx, int sy, int sw, int sh,
            ResizeMode horizontalMode,
            ResizeMode verticalMode
    ) {
        if (dw <= 0 || dh <= 0 || sw <= 0 || sh <= 0) {
            return;
        }

        int tileWidth = horizontalMode == ResizeMode.TILE ? sw : dw;
        int tileHeight = verticalMode == ResizeMode.TILE ? sh : dh;

        for (int y = 0; y < dh; y += tileHeight) {
            for (int x = 0; x < dw; x += tileWidth) {
                int destWidth = Math.min(tileWidth, dw - x);
                int destHeight = Math.min(tileHeight, dh - y);

                int sourceWidth = horizontalMode == ResizeMode.TILE
                    ? destWidth : sw;

                int sourceHeight = verticalMode == ResizeMode.TILE
                    ? destHeight : sh;

                g.drawImage(
                    sourceImage,
                    dx + x, dy + y,
                    dx + x + destWidth, dy + y + destHeight,
                    sx, sy,
                    sx + sourceWidth, sy + sourceHeight,
                    null
                );
            }
        }
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(sourceImage.getWidth(), sourceImage.getHeight());
    }

    @Override
    public void render(Graphics2D graphics) {
        if (image != null) {
            graphics.drawImage(image, 0, 0, null);
        }
    }

    private static RegionResizeMode[][] copyRegionResizeModes(RegionResizeMode[][] modes) {
        if (modes == null || modes.length != 3) {
            throw new IllegalArgumentException("Resize modes must contain exactly 3 rows");
        }
        RegionResizeMode[][] copy = new RegionResizeMode[3][3];

        for (int y = 0; y < 3; y++) {
            if (modes[y] == null || modes[y].length != 3) {
                throw new IllegalArgumentException("Each resize mode row must contain exactly 3 entries");
            }
            for (int x = 0; x < 3; x++) {
                if (modes[y][x] == null) {
                    throw new IllegalArgumentException("Resize modes cannot contain null entries");
                }
                copy[y][x] = modes[y][x];
            }
        }
        return copy;
    }

    public void setRegionResizeMode(RegionResizeMode[][] resizeModes) {
        this.resizeModes = copyRegionResizeModes(resizeModes);
    }

    public RegionResizeMode getRegionMode(Region region) {
        if (region == null) {
            throw new IllegalArgumentException("Region cannot be null");
        }
        return resizeModes[region.ordinal() / 3][region.ordinal() % 3];
    }

    public RegionResizeMode[][] getResizeModes() {
        return resizeModes;
    }

    public Insets getBorders() {
        return (Insets) borders.clone();
    }
}
