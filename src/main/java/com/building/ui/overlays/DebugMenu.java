package com.building.ui.overlays;

import java.util.HashSet;
import java.util.Set;
import java.util.function.DoubleConsumer;
import java.awt.geom.Point2D;

import com.building.ui.component.UILabel;
import com.building.ui.container.UIContainer;
import com.building.ui.layout.SizeSpec;
import com.building.ui.layout.layouts.VerticalLayout;
import com.building.input.InputDispatcher;
import com.building.input.InputEvent;
import com.building.input.InputListener;
import com.building.input.Key;
import com.building.projection.IsometricProjection;

public class DebugMenu extends UIContainer implements InputListener {

    private final UILabel fpsLabel;
    private final UILabel mousePositionLabel;
    private final UILabel isoPositionLabel;
    private final UILabel keysLabel;

    private Set<Key> keysDown = new HashSet<>();
    public double fps;
    private Point2D isoPosition;
    private Point2D mousePosition;

    public DebugMenu(InputDispatcher dispatcher) {

        setBounds(10,10,300,120);

        setVisible(false);
        setEnabled(true);

        fpsLabel = new UILabel();
        mousePositionLabel = new UILabel();
        isoPositionLabel = new UILabel();
        keysLabel = new UILabel();

        fpsLabel.setSpec(SizeSpec.preferred());
        mousePositionLabel.setSpec(SizeSpec.preferred());
        isoPositionLabel.setSpec(SizeSpec.preferred());
        keysLabel.setSpec(SizeSpec.preferred());

        setLayout(new VerticalLayout(0));

        add(fpsLabel, null);
        add(mousePositionLabel, null);
        add(isoPositionLabel, null);
        add(keysLabel, null);

        arrange();

        dispatcher.subscribe(this, InputEvent.Type.KEY_PRESSED, 
            event -> {setVisible(!isVisible()); System.out.println("F3 Pressed! " + isVisible());},
            event -> event.getData() == Key.F3
        );

        dispatcher.subscribe(this, InputEvent.Type.KEY_PRESSED,
            event -> keysDown.add((Key) event.getData())
        );

        dispatcher.subscribe(this, InputEvent.Type.KEY_RELEASED, 
            event -> keysDown.remove((Key) event.getData())
        );

        setUpdateCallback(new DoubleConsumer() {
            
            public void accept(double deltaTime) {
                mousePosition = dispatcher.getMousePosition();
                isoPosition = IsometricProjection.screenToWorld(mousePosition.getX(), mousePosition.getY());

                fpsLabel.setText("FPS: " + fps);
                isoPositionLabel.setText("Isometric Mouse Position: (" + Math.round(isoPosition.getX()) + ", " + Math.round(isoPosition.getY()) + ")");
                mousePositionLabel.setText("Mouse Position: (" + mousePosition.getX() + ", " + mousePosition.getY() + ")");
                keysLabel.setText("Keys Down: " + keysDown);
            }
        });
    }
}
