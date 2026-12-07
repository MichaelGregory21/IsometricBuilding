package com.building.core.state;

import java.awt.Point;
import java.awt.geom.Point2D;
import java.util.Set;

import com.building.input.Key;
import com.building.model.Building;
import com.building.projection.IsometricProjection;
import com.building.rendering.Camera;
import com.building.rendering.Renderer;

public class BuildingState implements GameState {

    private final Building building;
    private final Camera camera;
    private int prevMouseWheelRotation = 0;

    private Point hoveredTile;

    public BuildingState(Building building, Camera camera) {
        this.building = building;
        this.camera = camera;
    }

    @Override
    public void update(double deltaTime, Set<Key> heldKeys, Point2D mousePosition, boolean[] mousePressed, int mouseWheelRotation) {
        if (heldKeys.contains(Key.W)) {
            camera.move(0, -5);
        }
        if (heldKeys.contains(Key.A)) {
            camera.move(-5, 0);
        }
        if (heldKeys.contains(Key.S)) {
            camera.move(0, 5);
        }
        if (heldKeys.contains(Key.D)) {
            camera.move(5, 0);
        }
        if (mouseWheelRotation != prevMouseWheelRotation) {
            int rotationDelta = mouseWheelRotation - prevMouseWheelRotation;
            if (heldKeys.contains(Key.SHIFT)) {
                camera.move(rotationDelta * 10, 0);
            } else {
                camera.move(0, rotationDelta * 10);
            }
            prevMouseWheelRotation = mouseWheelRotation;
        }

        hoveredTile = IsometricProjection.screenToTile(mousePosition.getX() + camera.getX(), mousePosition.getY() + camera.getY());
    }

    @Override
    public void render(Renderer renderer) {
        renderer.renderBuilding(building);
        renderer.renderTileHighlight(hoveredTile);
    }
    
}
