package com.building.ui.component;

import java.awt.geom.Point2D;

import com.building.ui.container.UIContainer;
import com.building.ui.input.UIInteractable;
import com.building.ui.layout.layouts.HorizontalLayout;

public class UITitleBar extends UIContainer implements UIInteractable {
    private final UILabel titleLabel;
    private final UIButton closeButton;

    private Runnable onClose;
    
    public UITitleBar(String title) {
        this.titleLabel = new UILabel(title);
        this.closeButton = new UIButton("X");
        setLayout(new HorizontalLayout(4));
        add(titleLabel);
        add(closeButton);
        closeButton.setAction(() -> {
            if (onClose != null) {
                onClose.run();
            }
        });
    }

    public void setOnClose(Runnable onClose) {
        this.onClose = onClose;
    }

    @Override
    public void onMouse1Pressed(Point2D point) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'onMouse1Pressed'");
    }

    @Override
    public void onMouse1Released(Point2D point) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'onMouse1Released'");
    }

    @Override
    public void onMouse1Clicked(Point2D point) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'onMouse1Clicked'");
    }

    @Override
    public void onMouse2Pressed(Point2D point) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'onMouse2Pressed'");
    }

    @Override
    public void onMouse2Released(Point2D point) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'onMouse2Released'");
    }

    @Override
    public void onMouse2Clicked(Point2D point) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'onMouse2Clicked'");
    }

    @Override
    public void onMouse3Pressed(Point2D point) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'onMouse3Pressed'");
    }

    @Override
    public void onMouse3Released(Point2D point) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'onMouse3Released'");
    }

    @Override
    public void onMouse3Clicked(Point2D point) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'onMouse3Clicked'");
    }

    @Override
    public void onPointerExit(Point2D localPosition) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'onPointerExit'");
    }

    @Override
    public void onPointerEnter(Point2D localPosition) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'onPointerEnter'");
    }

    @Override
    public void onPointerMove(Point2D localPosition) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'onPointerMove'");
    }
}