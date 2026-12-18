package com.building.ui.layout.layouts;

import java.awt.Dimension;
import java.awt.Insets;
import java.util.EnumMap;
import java.util.Map;

import com.building.ui.container.UIContainer;
import com.building.ui.UIElement;
import com.building.ui.layout.constraints.BorderConstraints;
import com.building.ui.layout.constraints.LayoutConstraints;

public class BorderLayout implements UILayout {

    public enum Region {
        NORTH,
        EAST,
        SOUTH,
        WEST,
        CENTER
    }

    private Map<Region, UIElement> resolveChildren(UIContainer container) {
        Map<Region, UIElement> regions = new EnumMap<>(Region.class);

        for (UIElement child : container.getChildren()) {
            LayoutConstraints constraints = container.getConstraints(child);

            if (constraints instanceof BorderConstraints borderConstraints) {
                Region region = borderConstraints.getRegion();
                if (regions.putIfAbsent(region, child) != null) {
                    throw new IllegalArgumentException("Multiple children cannot occupy the " + region + " region");
                }
            } else {
                throw new IllegalArgumentException("Every child in Border Layout must have Border Constraints");
            }
        }

        return regions;        
    }

    @Override
    public void arrange(UIContainer container) {
        Map<Region, UIElement> regions = resolveChildren(container);

        Insets padding = container.getPadding();

        double availableWidth = Math.max(0, container.getWidth() - padding.left - padding.right);
        double availableHeight = Math.max(0, container.getHeight() - padding.top - padding.bottom);

        UIElement north = regions.get(Region.NORTH);
        UIElement east = regions.get(Region.EAST);
        UIElement south = regions.get(Region.SOUTH);
        UIElement west = regions.get(Region.WEST);
        UIElement center = regions.get(Region.CENTER);

        double northHeight = north == null ? 0 : Math.min(getPreferredHeight(north), availableHeight);
        double southHeight = south == null ? 0 : Math.min(getPreferredHeight(south), availableHeight - northHeight);

        double middleHeight = availableHeight - northHeight - southHeight;

        double westWidth = west == null ? 0 : Math.min(getPreferredWidth(west), availableWidth);
        double eastWidth = east == null ? 0 : Math.min(getPreferredWidth(east), availableWidth - westWidth);

        double middleWidth = availableWidth - westWidth - eastWidth;

        double x = padding.left;
        double y = padding.top;

        if (north != null) {
            north.setBounds(x, y, availableWidth, northHeight);
        }

        if (east != null) {
            east.setBounds(x + availableWidth - eastWidth, y + northHeight, eastWidth, middleHeight);
        }

        if (south != null) {
            south.setBounds(x, y + availableHeight - southHeight, availableWidth, southHeight);
        }

        if (west != null) {
            west.setBounds(x, y + northHeight, westWidth, middleHeight);
        }

        if (center != null) {
            center.setBounds(x + westWidth, y + northHeight, middleWidth, middleHeight);
        }
        
    }

    @Override
    public Dimension getPreferredSize(UIContainer container) {
        Map<Region, UIElement> regions = resolveChildren(container);

        UIElement north = regions.get(Region.NORTH);
        UIElement east = regions.get(Region.EAST);
        UIElement south = regions.get(Region.SOUTH);
        UIElement west = regions.get(Region.WEST);
        UIElement center = regions.get(Region.CENTER);

        double northWidth = getPreferredWidthOrZero(north);
        double southWidth = getPreferredWidthOrZero(south);

        double westWidth = getPreferredWidthOrZero(west);
        double eastWidth = getPreferredWidthOrZero(east);
        double centerWidth = getPreferredWidthOrZero(center);

        double northHeight = getPreferredHeightOrZero(north);
        double southHeight = getPreferredHeightOrZero(south);
        
        double westHeight = getPreferredHeightOrZero(west);
        double eastHeight = getPreferredHeightOrZero(east);
        double centerHeight = getPreferredHeightOrZero(center);

        double middleWidth = westWidth + centerWidth + eastWidth;

        double middleHeight = Math.max(westHeight, Math.max(centerHeight, eastHeight));

        double preferredWidth = Math.max(middleWidth, Math.max(northWidth, southWidth));

        double preferredHeight = northHeight + middleHeight + southHeight;

        Insets padding = container.getPadding();

        return new Dimension((int) Math.ceil(preferredWidth + padding.left + padding.right), (int) Math.ceil(preferredHeight + padding.top + padding.bottom));
   }

   private double getPreferredWidth(UIElement child) {
        Dimension preferred = child.getPreferredSize();
        Insets padding = child.getPadding();

        return preferred.width + padding.left + padding.right;
    }

    private double getPreferredHeight(UIElement child) {
        Dimension preferred = child.getPreferredSize();
        Insets padding = child.getPadding();

        return preferred.height + padding.top + padding.bottom;
    }

    private double getPreferredWidthOrZero(UIElement child) {
        return child == null ? 0 : getPreferredWidth(child);
    }

    private double getPreferredHeightOrZero(UIElement child) {
        return child == null ? 0 : getPreferredHeight(child);
    }    

    @Override
    public boolean supportsConstraints(LayoutConstraints constraints) {
        return constraints instanceof BorderConstraints;
    }
    
}
