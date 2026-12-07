package com.building.rendering;

import java.awt.Graphics2D;

public class RenderContext {
    private Graphics2D graphics;
    private Camera camera;

    public RenderContext(Camera camera) {
        this.camera = camera;
    }

    public void setGraphics(Graphics2D graphics) {
        this.graphics = graphics;
    }

    public Graphics2D getGraphics() {
        return graphics;
    }

    public Camera getCamera() {
        return camera;
    }


}
