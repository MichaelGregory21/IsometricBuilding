package com.building.core.state;

import java.awt.geom.Point2D;
import java.util.Set;

import com.building.input.Key;
import com.building.rendering.Renderer;

public interface GameState {
    public void update(double deltaTime, Set<Key> heldKeys, Point2D mousePosition, boolean[] mousePressed, int mouseWheelRotation);
    public void render(Renderer renderer);
}
