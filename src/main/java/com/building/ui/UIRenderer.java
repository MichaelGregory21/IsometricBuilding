package com.building.ui;

import java.awt.Graphics2D;
import java.awt.geom.Rectangle2D;
import java.util.List;

import com.building.ui.container.UIContainer;

public class UIRenderer {
    public void render(Graphics2D graphics, List<UIElement> rootElements) {
        for (UIElement element : rootElements) {
            renderElement(graphics, element);
        }
    }

    private void renderElement(Graphics2D parentGraphics, UIElement element) {
        if (!element.isVisible()) {
            return;
        }

        Graphics2D graphics = (Graphics2D) parentGraphics.create();

        try {
            Rectangle2D bounds = element.getBounds();
            graphics.translate(bounds.getX(), bounds.getY());

            element.render(graphics);

            if (element instanceof UIContainer container) {
                Graphics2D childGraphics = (Graphics2D) graphics.create();

                try {
                    if (container.isClippingChildren()) {
                        childGraphics.clip(new Rectangle2D.Double(0, 0, element.getWidth(), element.getHeight()));
                    }
                    for (UIElement child : container.getChildren()) {
                        renderElement(childGraphics, child);
                    }
                } finally {
                    childGraphics.dispose();
                }
            }
        } finally {
            graphics.dispose();
        }
    }
}
