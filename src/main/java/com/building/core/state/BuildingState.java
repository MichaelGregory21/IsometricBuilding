package com.building.core.state;

import java.awt.geom.Point2D;
import java.util.Set;

import com.building.input.Key;
import com.building.model.Building;
import com.building.rendering.Camera;
import com.building.rendering.Renderer;

public class BuildingState implements GameState {

    private final Building building;
    private final Camera camera;

    public BuildingState(Building building, Camera camera) {
        this.building = building;
        this.camera = camera;
    }

    @Override
    public void update(double deltaTime, Set<Key> heldKeys, Point2D mousePosition, boolean[] mousePressed) {
        System.out.println("mousePosition: " + mousePosition + ", mousePressed: " + mousePressed[0] + ", " + mousePressed[1] + ", " + mousePressed[2]);
    }

    @Override
    public void render(Renderer renderer) {
        renderer.renderBuilding(building);
    }
    
}
