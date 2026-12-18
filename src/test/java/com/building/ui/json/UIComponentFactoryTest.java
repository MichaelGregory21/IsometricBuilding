package com.building.ui.json;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.awt.Color;

import org.junit.Test;

import com.building.ui.UIElement;
import com.building.ui.component.UILabel;
import com.fasterxml.jackson.databind.ObjectMapper;

public class UIComponentFactoryTest {
    
    @Test
    public void testCreateLabel() throws Exception {
        String json = """
            {
                "type": "label",
                "text": "Hello from JSON!",
                "color": "#FFFFFF",
                "font": {
                    "family": "Arial",
                    "style": "BOLD",
                    "size": 24
                }
            }
        """;
        ObjectMapper mapper = new ObjectMapper();
        UIComponentFactory factory = new UIComponentFactory();

        UIElement element = factory.create(mapper.readTree(json));

        assertTrue(element instanceof UILabel);

        UILabel label = (UILabel) element;

        assertEquals("Hello from JSON!", label.getText());
        assertEquals(Color.WHITE, label.getColor());
    }
}
