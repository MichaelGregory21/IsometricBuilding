package com.building.ui.component;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.font.LineMetrics;
import java.awt.geom.Rectangle2D;
import java.util.Objects;

import com.building.ui.UIElement;
import com.building.ui.layout.TextAlignment;
import com.building.ui.style.UIFontMetrics;

public class UILabel extends UIElement {

    private final double LINE_HEIGHT_MULTIPLIER = 0.8;

    private String text;
    private Font font;
    private Color color;
    private TextAlignment alignment = TextAlignment.LEFT;

    public UILabel(String text, Font font, Color color) {
        if (text != null) {
            this.text = text;
        } else {
            this.text = "";
        }
        if (font != null) {
            this.font = font;
        } else {
            this.font = new Font("Arial", Font.PLAIN, 20);
        }
        if (color != null) {
            this.color = color;
        } else {
            this.color = Color.BLACK;
        }
    }

    public UILabel(String text) {
        this(text, null, null);
    }

    public void setText(String text) {
        this.text = Objects.requireNonNull(text);
        invalidatePreferredSize();
    }

    public void setColor(Color color) {
        this.color = color;
    }

    public void setFont(Font font) {
        this.font = font;
    }


    @Override
    public Dimension getPreferredSize() {
        Rectangle2D bounds = font.getStringBounds(text, UIFontMetrics.CONTEXT);

        LineMetrics metrics = font.getLineMetrics(text, UIFontMetrics.CONTEXT);

        int width = (int) Math.ceil(bounds.getWidth());
        int height = (int) Math.ceil(metrics.getAscent() + metrics.getDescent()
        );

        return new Dimension(width, (int) Math.ceil(height * LINE_HEIGHT_MULTIPLIER));
    }


    @Override
    public void render(Graphics2D graphics) {
        graphics.setFont(font);
        graphics.setColor(color);

        FontMetrics metrics = graphics.getFontMetrics(font);
        Insets padding = getPadding();

        double contentX = getBounds().getX() + padding.left;
        double contentY = getBounds().getY() + padding.top;
        double contentWidth = getWidth() - padding.left - padding.right;
        double contentHeight = getHeight() - padding.top - padding.bottom;

        double textWidth = metrics.stringWidth(text);

        double x = switch(alignment) {
            case LEFT -> contentX;
            case CENTER -> contentX + (contentWidth - textWidth) / 2.0;
            case RIGHT -> contentX + contentWidth - textWidth;
        };

        double y = contentY + (contentHeight - metrics.getHeight()) / 2.0 + metrics.getAscent();

        graphics.drawString(text, (float) x, (float) y);
    }
    
}
