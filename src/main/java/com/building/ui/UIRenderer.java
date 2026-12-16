package com.building.ui;

import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.geom.Rectangle2D;
import java.util.List;

import com.building.ui.container.UIContainer;
import com.building.ui.style.UIRenderable;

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

            if (element.hasBackground() && element.isVisible() && element.isEnabled()) {
                element.getBackground().render(graphics);
            }

            if (element instanceof UIRenderable renderable && element.isVisible() && element.isEnabled()) {
                renderable.render(graphics);
            }

            if (element instanceof UIContainer container && element.isVisible() && element.isEnabled()) {
                Graphics2D childGraphics = (Graphics2D) graphics.create();

                try {
                    if (container.isClippingChildren()) {
                        Insets padding = container.getPadding();

                        childGraphics.clip(new Rectangle2D.Double(
                            padding.left,
                            padding.top,
                            Math.max(0, container.getWidth() - padding.left - padding.right),
                            Math.max(0, container.getHeight() - padding.top - padding.bottom)
                        ));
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
