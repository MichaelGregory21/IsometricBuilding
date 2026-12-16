package com.building.ui.layout.layouts;

import com.building.ui.container.UIContainer;
import com.building.ui.layout.constraints.LayoutConstraints;

import java.awt.Dimension;

public interface UILayout {
    void arrange(UIContainer container);
    Dimension getPreferredSize(UIContainer container);
    boolean supportsConstraints(LayoutConstraints constraints);
}
