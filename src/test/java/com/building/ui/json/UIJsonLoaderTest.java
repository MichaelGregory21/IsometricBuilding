package com.building.ui.json;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

import java.io.IOException;

import org.junit.Test;

import com.fasterxml.jackson.databind.JsonNode;

public class UIJsonLoaderTest {
    private final UIJsonLoader loader = new UIJsonLoader();

    @Test
    public void testLoadValidJson() throws IOException {
        JsonNode root = loader.load("test.json");

        assertEquals("label", root.get("type").asText());
        assertEquals("testLabel", root.get("id").asText());
        assertEquals("Hello from JSON!", root.get("text").asText());
    }

    @Test
    public void testLoadMissingResource() {
        try {
            loader.load("nonexistent.json");
            fail("Expected IOException for missing resource");
        } catch (IOException e) {
            assertEquals("UI resource not found: nonexistent.json", e.getMessage());
        }
    }

    @Test
    public void testLoadMalformedJson() {
        try {
            loader.load("malformed.json");
            fail("Expected IOException for malformed JSON");
        } catch (IOException e) {
            // Expected: Jackson cannot parse malformed JSON
        }
    }
}
