package com.building.ui.layout.layouts;

import com.building.ui.UIElement;
import com.building.ui.layout.SizeSpec;

public class VerticalLayout extends ListLayout {

    public VerticalLayout(int spacing, CrossAlignment crossAlignment) {
        super(spacing, crossAlignment);
    }

    public VerticalLayout(int spacing) {
        super(spacing, CrossAlignment.STRETCH);
    }

    @Override
    protected SizeSpec getPrimarySpec(UIElement child) {
        return child.getHeightSpec();
    }

    @Override
    protected boolean isVertical() {
        return true;
    }

    
}
