package com.building.ui.layout.constraints;

import com.building.ui.layout.layouts.BorderLayout.Region;

public class BorderConstraints implements LayoutConstraints {
    

    private final Region region;

    public BorderConstraints(Region region) {
        if (region == null) {
            throw new IllegalArgumentException("Region cannot be null");
        }
        this.region = region;
    }

    public Region getRegion() {
        return region;
    }
}
