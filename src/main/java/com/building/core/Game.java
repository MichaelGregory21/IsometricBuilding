package com.building.core;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.DoubleConsumer;

import com.building.core.state.BuildingState;
import com.building.core.state.GameState;
import com.building.input.InputEvent;
import com.building.input.InputQueue;
import com.building.input.InputDispatcher;
import com.building.input.InputHandler;
import com.building.input.Key;
import com.building.model.Building;
import com.building.model.Floor;
import com.building.projection.IsometricProjection;
import com.building.rendering.Camera;
import com.building.rendering.Renderer;
import com.building.ui.UIManager;
import com.building.ui.UIRenderer;
import com.building.ui.component.UILabel;
import com.building.ui.overlays.DebugMenu;
import com.building.rendering.RenderContext;

public class Game {

    private final int MAX_INPUT_EVENTS_PER_FRAME = 32;

    private GameState currentState;

    private final GameLoop gameLoop;
    private final GamePanel gamePanel;

    private final Renderer renderer;
    private final Camera camera;

    @SuppressWarnings("unused")
    private final InputHandler inputHandler;
    private final InputQueue inputQueue = new InputQueue();
    private final InputDispatcher inputDispatcher = new InputDispatcher(inputQueue, MAX_INPUT_EVENTS_PER_FRAME);

    private final UIManager uiManager;
    private final UIRenderer uiRenderer;

    public Game() {
        Building building = makeBuilding();

        camera = new Camera();
        currentState = new BuildingState(building, camera);
        
        RenderContext context = new RenderContext(camera);
        renderer = new Renderer(context);

        gamePanel = new GamePanel(this);
        gameLoop = new GameLoop(dt -> update(dt), this::processInput, gamePanel::render);

        this.inputHandler = new InputHandler(gamePanel.getPanel(), inputQueue);

        uiManager = new UIManager(inputDispatcher);
        uiRenderer = new UIRenderer();

        DebugMenu debug = new DebugMenu();
        debug.setUpdateCallback(new DoubleConsumer() {
            Set<Key> keysdown = new HashSet<>();
            @SuppressWarnings("unlikely-arg-type")
            public void accept(double deltaTime) {
                Point2D mousePosition = inputQueue.getMousePosition();
                Point2D isoPosition = IsometricProjection.screenToWorld(mousePosition.getX(), mousePosition.getY());
                inputDispatcher.subscribe(debug, InputEvent.Type.KEY_PRESSED, event -> {
                    Key key = (Key) event.getData();
                    keysdown.add(key);
                    if (key == Key.F) {
                        debug.setVisible(!debug.isVisible());
                    }
                });
                inputDispatcher.subscribe(debug, InputEvent.Type.KEY_RELEASED, event -> {
                    Key key = (Key) event.getData();
                    keysdown.remove(key);
                });
                double fps = gameLoop.getFPS();
                debug.fpsLabel.setText("FPS: " + fps);
                debug.isoPositionLabel.setText("Projected Mouse Position: (" + Math.round(isoPosition.getX()) + ", " + Math.round(isoPosition.getY()) + ")");
                debug.mousePositionLabel.setText("Mouse Position: (" + mousePosition.getX() + ", " + mousePosition.getY() + ")");
                debug.keysLabel.setText("Keys Down: " + keysdown);
            }
        });

        UILabel label = new UILabel("Hello World", new Font("Arial", Font.PLAIN, 20), Color.black);
        label.setPosition(100, 100);
        label.setUpdateCallback(new DoubleConsumer() {
            private double elapsedTime;

            @Override
            public void accept(double deltaTime) {
                elapsedTime += deltaTime;

                double angularSpeed = 2 * Math.PI;

                double offsetX = 10 * Math.cos(angularSpeed * elapsedTime);
                double offsetY = 10 * Math.sin(angularSpeed * elapsedTime);

                label.setPosition(50 + offsetX, 50 + offsetY);

                float red = (float) (0.5 + 0.5 * Math.sin(angularSpeed * elapsedTime));
                float green = (float) (0.5 + 0.5 * Math.sin(angularSpeed * elapsedTime - 2 * Math.PI / 3));
                float blue = (float) (0.5 + 0.5 * Math.sin(angularSpeed * elapsedTime - 4 * Math.PI / 3));

                label.setColor(new Color(red, green, blue));
            }
        });

        uiManager.add(debug);
        uiManager.add(label);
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
        uiManager.update(deltaTime);
    }

    public void render(Graphics2D graphics) {
        currentState.render(renderer);
        uiRenderer.render(graphics, uiManager.getRootElements());
    }

    private void processInput() {
        inputDispatcher.handleInputs();
    }
}