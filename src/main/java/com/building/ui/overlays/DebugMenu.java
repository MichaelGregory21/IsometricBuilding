package com.building.ui.overlays;

import java.awt.Graphics2D;
import java.util.List;
import java.awt.geom.Point2D;

import com.building.ui.component.UILabel;
import com.building.ui.container.UIContainer;
import com.building.ui.layout.SizeSpec;
import com.building.ui.layout.UILayout;
import com.building.ui.layout.layouts.VerticalLayout;
import com.building.input.InputListener;
import com.building.input.Key;;

public class DebugMenu extends UIContainer implements InputListener{

    public final UILabel fpsLabel;
    public final UILabel mousePositionLabel;
    public final UILabel isoPositionLabel;
    public final UILabel keysLabel;

    private double fps;
    private Point2D mousePosition;
    private Point2D isoPosition;
    private List<Key> keys;

    public DebugMenu() {

        fpsLabel = new UILabel("FPS: --");
        mousePositionLabel = new UILabel("Mouse: --");
        isoPositionLabel = new UILabel("Isometric: --");
        keysLabel = new UILabel("Keys: --");

        fpsLabel.setHeightSpec(SizeSpec.preferred());
        fpsLabel.setWidthSpec(SizeSpec.preferred());

        mousePositionLabel.setHeightSpec(SizeSpec.preferred());
        mousePositionLabel.setWidthSpec(SizeSpec.preferred());

        isoPositionLabel.setHeightSpec(SizeSpec.preferred());
        isoPositionLabel.setWidthSpec(SizeSpec.preferred());

        keysLabel.setHeightSpec(SizeSpec.preferred());
        keysLabel.setWidthSpec(SizeSpec.preferred());

        UILayout layout = new VerticalLayout(0);
        setLayout(layout);

        add(fpsLabel, null);
        add(mousePositionLabel, null);
        add(isoPositionLabel, null);
        add(keysLabel, null);

        arrange();

        System.out.println(fpsLabel.getBounds());
        System.out.println(mousePositionLabel.getBounds());
        System.out.println(isoPositionLabel.getBounds());
        System.out.println(keysLabel.getBounds());
    }

    @Override
    public void render(Graphics2D graphics) {}
}
