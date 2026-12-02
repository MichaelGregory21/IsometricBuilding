package com.building.core;

import java.awt.Graphics2D;
import java.awt.geom.Point2D;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.building.core.state.BuildingState;
import com.building.core.state.GameState;
import com.building.input.InputQueue;
import com.building.input.Key;
import com.building.input.InputEvent;
import com.building.input.InputHandler;
import com.building.model.Building;
import com.building.model.Floor;
import com.building.projection.IsometricProjection;
import com.building.rendering.Camera;
import com.building.rendering.Renderer;
import com.building.rendering.RenderContext;

public class Game {

    private final int MAX_INPUT_EVENTS_PER_FRAME = 32;

    private GameState currentState;

    private final GameLoop gameLoop;
    private final GamePanel gamePanel;

    private final Renderer renderer;
    private final Camera camera;
    private final IsometricProjection projection;

    @SuppressWarnings("unused")
    private final InputHandler inputHandler;
    private final InputQueue inputQueue = new InputQueue();

    private final Set<Key> heldKeys = new HashSet<>();
    private final Point2D mousePosition = new Point2D.Double();
    private final boolean[] mousePressed = new boolean[3];
    private int mouseWheelRotation = 0;

    public Game() {
        Building building = makeBuilding();

        camera = new Camera();
        projection = new IsometricProjection();
        currentState = new BuildingState(building, camera);
        
        RenderContext context = new RenderContext(projection, camera);
        renderer = new Renderer(context);

        gamePanel = new GamePanel(this);
        gameLoop = new GameLoop(dt -> update(dt), this::processInput, gamePanel::render);

        this.inputHandler = new InputHandler(gamePanel.getPanel(), inputQueue);
    }

    public void start() {
        gameLoop.start();
    }

    public void stop() {
        gameLoop.stop();
    }

    public GamePanel getGamePanel() {
        return gamePanel;
    }

    private Building makeBuilding() {
        Building building = new Building();

        Floor floor = Floor.createRectangular(8, 10, 0);
        building.addFloor(floor);

        return building;
    }

    public void setGraphics(Graphics2D graphics) {
        renderer.getContext().setGraphics(graphics);
    }
    
    public void update(double deltaTime) {
        processInput();
        currentState.update(deltaTime, heldKeys, mousePosition, mousePressed, mouseWheelRotation);
    }

    public void render(Graphics2D graphics) {
        currentState.render(renderer);
    }

    private void processInput() {
        List<InputEvent> events = inputQueue.drainEvents(MAX_INPUT_EVENTS_PER_FRAME);
        for (InputEvent event : events) {
            switch (event.getType()) {
                case KEY_PRESSED -> {
                    Key key = (Key) event.getData();
                    heldKeys.add(key);
                }
                case KEY_RELEASED -> {
                    Key key = (Key) event.getData();
                    heldKeys.remove(key);
                }
                case MOUSE_1_PRESSED -> {
                    Point2D position = (Point2D) event.getData();
                    mousePosition.setLocation(position);
                    mousePressed[0] = true;
                }
                case MOUSE_2_PRESSED -> {
                    Point2D position = (Point2D) event.getData();
                    mousePosition.setLocation(position);
                    mousePressed[1] = true;
                }
                case MOUSE_3_PRESSED -> {
                    Point2D position = (Point2D) event.getData();
                    mousePosition.setLocation(position);
                    mousePressed[2] = true;
                }
                case MOUSE_1_RELEASED -> {
                    Point2D position = (Point2D) event.getData();
                    mousePosition.setLocation(position);
                    mousePressed[0] = false;
                }
                case MOUSE_2_RELEASED -> {
                    Point2D position = (Point2D) event.getData();
                    mousePosition.setLocation(position);
                    mousePressed[1] = false;
                }
                case MOUSE_3_RELEASED -> {
                    Point2D position = (Point2D) event.getData();
                    mousePosition.setLocation(position);
                    mousePressed[2] = false;
                }
                case MOUSE_1_CLICKED -> {
                    Point2D position = (Point2D) event.getData();
                    mousePosition.setLocation(position);
                }
                case MOUSE_2_CLICKED -> {
                    Point2D position = (Point2D) event.getData();
                    mousePosition.setLocation(position);
                }
                case MOUSE_3_CLICKED -> {
                    Point2D position = (Point2D) event.getData();
                    mousePosition.setLocation(position);
                }
                case MOUSE_WHEEL_MOVED -> {
                    int rotation = (int) event.getData();
                    mouseWheelRotation += rotation;
                }
            }
        }
    System.out.println("Held keys: " + heldKeys);
    System.out.println("Mouse position: " + mousePosition);
    System.out.println("Mouse down: " + java.util.Arrays.toString(mousePressed));
    System.out.println("Mouse wheel rotation: " + mouseWheelRotation);
    mousePosition.setLocation(inputQueue.getMousePosition());
    }
}