package com.building.ui.json;

import java.awt.Color;
import java.awt.Font;

import com.building.ui.UIElement;
import com.building.ui.component.UIButton;
import com.building.ui.component.UILabel;
import com.building.ui.container.UIContainer;
import com.building.ui.container.UIPanel;
import com.building.ui.layout.CrossAlignment;
import com.building.ui.layout.SizeSpec;
import com.building.ui.layout.TextAlignment;
import com.building.ui.layout.constraints.BorderConstraints;
import com.building.ui.layout.constraints.GridConstraints;
import com.building.ui.layout.constraints.LayoutConstraints;
import com.building.ui.layout.constraints.ListConstraints;
import com.building.ui.layout.layouts.BorderLayout;
import com.building.ui.layout.layouts.FlowLayout;
import com.building.ui.layout.layouts.HorizontalLayout;
import com.building.ui.layout.layouts.ListLayout;
import com.building.ui.layout.layouts.UILayout;
import com.building.ui.layout.layouts.VerticalLayout;
import com.building.ui.layout.layouts.GridLayout;
import com.building.ui.window.UIWindow;
import com.fasterxml.jackson.databind.JsonNode;

public class UIComponentFactory {
    
    public UIElement create(JsonNode node) {
        if (node == null || !node.isObject() || !node.hasNonNull("type")) {
            throw new IllegalArgumentException("UI Component must be a JSON Object with a type property");
        }
        String type = node.path("type").asText();

        UIElement element = switch (type) {
            case "label" -> createLabel(node);
            case "button" -> createButton(node);
            case "panel" -> createPanel(node);
            case "window" -> createWindow(node);
            default -> throw new IllegalArgumentException("Unknown UI component type: " + type);
        };

        applyCommonProperties(element, node);

        return element;
    }

    // -------------------------------------------------------------
    // COMPONENTS
    // -------------------------------------------------------------

    private UILabel createLabel(JsonNode node) {
        String text = node.path("text").asText("");

        UILabel label = new UILabel(text);

        if (node.has("color")) {
            label.setColor(Color.decode(node.get("color").asText()));
        }
        if (node.has("font")) {
            JsonNode fontNode = node.get("font");

            String family = fontNode.path("family").asText("Arial");
            int size = fontNode.path("size").asInt(20);
            int style = switch (fontNode.path("style").asText("PLAIN").toUpperCase()) {
                case "BOLD" -> Font.BOLD;
                case "ITALIC" -> Font.ITALIC;
                case "BOLD_ITALIC" -> Font.BOLD | Font.ITALIC;
                default -> Font.PLAIN;
            };
            label.setFont(new Font(family, style, size));
        }
        if (node.has("alignment")) {
            label.setAlignment(TextAlignment.valueOf(node.get("alignment").asText().toUpperCase()));
        }
        return label;
    }

    private UIButton createButton(JsonNode node) {
        UIButton button = new UIButton(node.path("text").asText(""));

        if (node.has("action")) {
            String action = node.get("action").asText();

            button.setAction(createAction(action, button));
        }
        createChildren(button, node);
        return button;
    }
    
    private UIPanel createPanel(JsonNode node) {
        UIPanel panel = new UIPanel();

        if (node.has("layout")) {
            panel.setLayout(createLayout(node.get("layout")));
        }

        createChildren(panel, node);

        return panel;
    }

    private UIWindow createWindow(JsonNode node) {
        String title = node.path("title").asText("");

        UIWindow window = new UIWindow(title);

        if (node.has("layout")) {
            window.getContentPanel().setLayout(createLayout(node.get("layout")));
        }

        createChildren(window.getContentPanel(), node);

        return window;
    }

    // -------------------------------------------------------------
    // ACTIONS
    // -------------------------------------------------------------

    private Runnable createAction(String action, UIElement element) {
        return switch (action) {
            case "hideSelf" -> () -> element.setVisible(false);
            default -> throw new IllegalArgumentException("Unknown UI action: " + action);
        };
    }
    // -------------------------------------------------------------
    // COMMON PROPERTIES
    // -------------------------------------------------------------

    private void applyCommonProperties(UIElement element, JsonNode node) {
        if (node.has("visible")) {
            element.setVisible(node.get("visible").asBoolean());
        }

        if (node.has("enabled")) {
            element.setEnabled(node.get("enabled").asBoolean());
        }

        if (node.has("width")) {
            element.setWidthSpec(createSizeSpec(node.get("width")));
        }

        if (node.has("height")) {
            element.setHeightSpec(createSizeSpec(node.get("height")));
        }

        if (node.has("backgroundColor")) {
            Color color = Color.decode(node.get("backgroundColor").asText());
            element.setBackground(color);
        }
    }

    private SizeSpec createSizeSpec(JsonNode node) {
        String type = node.path("type").asText("PREFERRED").toUpperCase();

        int minSize = node.path("minSize").asInt(0);
        int maxSize = node.path("maxSize").asInt(Integer.MAX_VALUE);

        return switch (type) {
            case "FIXED" -> SizeSpec.fixed(
                node.path("value").asInt(),
                minSize,
                maxSize
            );

            case "PROPORTIONAL" -> {
                rejectMinMax(node, type);
                yield SizeSpec.proportional(
                    node.path("value").asDouble()
                );
            }

            case "FILL" -> {
                rejectMinMax(node, type);
                yield SizeSpec.fill();
            }

            case "PREFERRED" -> {
                rejectMinMax(node, type);
                yield SizeSpec.preferred();
            }

            default -> throw new IllegalArgumentException(
                "Unknown size specification: " + type
            );
        };
    }

    private void rejectMinMax(JsonNode node, String type) {
        if (node.has("minSize") || node.has("maxSize")) {
            throw new IllegalArgumentException("minSize and maxSize are currently only supported for FIXED size specifications");
        }
    }

    // -------------------------------------------------------------
    // CHILDREN
    // -------------------------------------------------------------

    private void createChildren(UIContainer container, JsonNode node) {
        JsonNode children = node.path("children");

        if (!children.isArray()) {
            return;
        }

        UILayout layout = container.getLayout();

        for (JsonNode childNode : children) {
            UIElement child = create(childNode);

            LayoutConstraints constraints = createConstraints(childNode.path("constraints"), layout);

            container.add(child, constraints);
        }
    }

    // -------------------------------------------------------------
    // LAYOUT CREATION
    // -------------------------------------------------------------

    private UILayout createLayout(JsonNode node) {
        String type = node.path("type").asText().toUpperCase();

        int spacing = node.path("spacing").asInt(0);

        return switch (type) {
            case "BORDER" -> new BorderLayout();
            case "VERTICAL" -> new VerticalLayout(spacing);
            case "HORIZONTAL" -> new HorizontalLayout(spacing);
            case "FLOW" -> new FlowLayout(node.path("horizontalGap").asInt(0),
                                        node.path("verticalGap").asInt(0),
                                        createAlignment(node.path("horizontalAlignment")),
                                        createAlignment(node.path("verticalAlignment")));
            case "GRID" -> new GridLayout(node.path("columns").asInt(1),
                                        node.path("horizontalGap").asInt(0),
                                        node.path("verticalGap").asInt(0),
                                        createAlignment(node.path("horizontalAlignment")),
                                        createAlignment(node.path("verticalAlignment")));
            default -> throw new IllegalArgumentException("Unknown layout type: " + type);
        };
    }

    private CrossAlignment createAlignment(JsonNode node) {
        return CrossAlignment.valueOf(node.asText("START").toUpperCase());
    }

    private LayoutConstraints createConstraints(JsonNode node, UILayout layout) {
        if (node.isMissingNode() || node.isNull()) {
            if (layout instanceof BorderLayout) {
                throw new IllegalArgumentException("Every child in Border Layout requires a region constraint");
            }
            return null;
        }

        if (layout instanceof BorderLayout) {
            String region = node.path("region").asText("");

            if (region.isBlank()) {
                throw new IllegalArgumentException(
                    "Border constraints require a region"
                );
            }
            return new BorderConstraints(BorderLayout.Region.valueOf(region.toUpperCase()));
        }

        if (layout instanceof GridLayout) {
            if (!node.has("row") || !node.has("column")) {
                throw new IllegalArgumentException(
                    "Grid constraints require both row and column"
                );
            }
            return new GridConstraints(node.path("row").asInt(0), node.path("column").asInt(0));
        }

        if (layout instanceof FlowLayout || layout instanceof ListLayout) {
            if (node.has("index")) {
                return new ListConstraints(
                    node.get("index").asInt()
                );
            }

            return null;
        }

        throw new IllegalArgumentException("Constraints are not supported by this layout");
    }
}
