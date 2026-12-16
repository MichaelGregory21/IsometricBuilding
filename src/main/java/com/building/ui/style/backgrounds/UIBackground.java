package com.building.ui.style.backgrounds;

import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Insets;

import com.building.ui.UIElement;
import com.building.ui.style.UIRenderable;

public abstract class UIBackground extends UIElement implements UIRenderable {

    public abstract void resize(int width, int height);

    @Override
    public abstract Dimension getPreferredSize();

    @Override
    public abstract void render(Graphics2D graphics);

    public abstract Insets getBorders();
}
