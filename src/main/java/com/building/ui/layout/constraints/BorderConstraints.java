package com.building.ui.layout.constraints;

public class BorderConstraints implements LayoutConstraints {
    public enum Region {
        NORTH,
        EAST,
        SOUTH,
        WEST,
        CENTER
    }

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
