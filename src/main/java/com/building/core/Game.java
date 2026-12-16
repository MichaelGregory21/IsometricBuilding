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
import com.building.rendering.ImageUtils;
import com.building.rendering.Renderer;
import com.building.ui.UIManager;
import com.building.ui.UIRenderer;
import com.building.ui.component.UIButton;
import com.building.ui.layout.CrossAlignment;
import com.building.ui.layout.SizeSpec;
import com.building.ui.layout.layouts.GridLayout;
import com.building.ui.overlays.DebugMenu;
import com.building.ui.style.backgrounds.UINinePanelBackground;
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

        UIWindow window = new UIWindow();
        window.setBounds(100, 100, 400, 800);
        BufferedImage sprite;
        try {
            sprite = ImageIO.read(getClass().getResourceAsStream("/assets/window texture.png"));
        } catch (IOException e) {
            e.printStackTrace();
            sprite = new BufferedImage(0, 0, 0, null);
        }
        double scale = 5.0;
        sprite = ImageUtils.scale(sprite, scale);
        UINinePanelBackground background = new UINinePanelBackground(sprite, new Insets((int) Math.ceil(1 * scale), 
                                                                                        (int) Math.ceil(2 * scale), 
                                                                                        (int) Math.ceil(4 * scale), 
                                                                                        (int) Math.ceil(2 * scale)));
        window.setBackground(background);
        window.setClippingChildren(true);
        window.setLayout(new GridLayout(3,10, 10, CrossAlignment.CENTER, CrossAlignment.CENTER));
        window.setPadding(new Insets(10, 10, 10, 10));

        uiManager.add(window);

        for (int i = 0; i < 50; i++) {
            UIButton indexButton = new UIButton("Label " + (i+1));
            indexButton.setWidthSpec(SizeSpec.fill());
            indexButton.setAction(indexButton::delete);
            window.add(indexButton);
        }        

        uiManager.add(debug);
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