package com.building.ui.layout.layouts;

import com.building.ui.UIElement;
import com.building.ui.layout.CrossAlignment;
import com.building.ui.layout.SizeSpec;

public class HorizontalLayout extends ListLayout {

    public HorizontalLayout(int spacing, CrossAlignment crossAlignment) {
        super(spacing, crossAlignment);
    }

    public HorizontalLayout(int spacing) {
        super(spacing);
    }

    @Override
    protected SizeSpec getPrimarySpec(UIElement child) {
        return child.getWidthSpec();
    }

    @Override
    protected boolean isVertical() {
        return false;
    }
    
}
