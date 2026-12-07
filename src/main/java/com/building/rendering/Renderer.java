package com.building.rendering;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Polygon;
import java.awt.geom.Point2D;

import com.building.model.Building;
import com.building.model.Floor;
import com.building.model.Tile;
import com.building.projection.IsometricProjection;

public class Renderer {

    private final RenderContext context;

    public Renderer(RenderContext context) {
        this.context = context;
    }

    public void renderBuilding(Building building) {
        Floor floor = building.getFloor(0);
        for (Tile tile : floor.getTiles()) {
            renderTile(tile);
        }
    }

    private void renderTile(Tile tile) {
        Point2D screen = IsometricProjection.worldToScreen(tile.getX() + 0.5, tile.getY() + 0.5);
        double screenX = screen.getX() - context.getCamera().getX();
        double screenY = screen.getY() - context.getCamera().getY();

        context.getGraphics().drawImage(tile.getSprite(), (int) screenX - 32, (int) screenY - 32, null);
    } 
    
    public void renderTileHighlight(Point tile) {
    if (tile == null) {
        return;
    }

    Point2D position = IsometricProjection.worldToScreen(
            tile.x + 1,
            tile.y
    );

    position.setLocation(position.getX() - context.getCamera().getX(), position.getY() - context.getCamera().getY());

    Graphics2D g = context.getGraphics();

    g.setColor(new Color(255, 0, 0, 100));

    Polygon diamond = new Polygon(
            new int[] {
                (int) position.getX(),
                (int) position.getX() + 32,
                (int) position.getX(),
                (int) position.getX() - 32
            },
            new int[] {
                (int) position.getY() - 16,
                (int) position.getY(),
                (int) position.getY() + 16,
                (int) position.getY()
            },
            4
    );

    g.fillPolygon(diamond);
}

    public RenderContext getContext() {
        return context;
    }
}
