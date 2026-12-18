package com.building.core;

import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.image.BufferedImage;
import java.io.IOException;

import javax.imageio.ImageIO;

import com.building.core.state.BuildingState;
import com.building.core.state.GameState;
import com.building.input.InputQueue;
import com.building.input.InputDispatcher;
import com.building.input.InputHandler;
import com.building.model.Building;
import com.building.model.Floor;
import com.building.rendering.Camera;
import com.building.rendering.Renderer;
import com.building.ui.UIManager;
import com.building.ui.UIRenderer;
import com.building.ui.component.UIButton;
import com.building.ui.component.UILabel;
import com.building.ui.container.UIPanel;
import com.building.ui.layout.SizeSpec;
import com.building.ui.layout.constraints.GridConstraints;
import com.building.ui.layout.layouts.GridLayout;
import com.building.ui.layout.layouts.HorizontalLayout;
import com.building.ui.layout.layouts.VerticalLayout;
import com.building.ui.overlays.DebugMenu;
import com.building.ui.window.UIWindow;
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

    DebugMenu debug;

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

        debug = new DebugMenu(inputDispatcher);      
        uiManager.add(debug);

        UIWindow window = new UIWindow("Window Title");
        window.setBounds(100, 100, 800, 600);

        UIPanel windowPanel = window.getContentPanel();

        UIPanel leftPanel = new UIPanel();
        UIPanel rightPanel = new UIPanel();

        leftPanel.setWidthSpec(SizeSpec.proportional(0.2));
        rightPanel.setWidthSpec(SizeSpec.proportional(0.8));

        windowPanel.add(leftPanel);
        windowPanel.add(rightPanel);

        leftPanel.setLayout(new VerticalLayout(3));
        rightPanel.setLayout(new GridLayout(4, 3, 3));

        windowPanel.setLayout(new HorizontalLayout(0));

        for (int i = 0; i < 10; i++) {
            leftPanel.add(new UILabel("Label #" + (i+1)));
        }

        for (int y = 0; y < 4; y++){
            for (int x = 0; x < 4; x++) {
                UIButton button = new UIButton("Button (" + (x+1) + ", " + (y+1) + ")");
                button.setAction(() -> button.setEnabled(false));
                rightPanel.add(button, new GridConstraints(x, y));
            }
        }

        uiManager.add(window);        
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
        debug.fps = gameLoop.getFPS();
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