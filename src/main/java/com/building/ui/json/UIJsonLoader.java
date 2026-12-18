package com.building.ui.json;

import java.io.IOException;
import java.io.InputStream;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

public class UIJsonLoader {
    
    private final ObjectMapper mapper;

    public UIJsonLoader() {
        this.mapper = new ObjectMapper();
    }

    public JsonNode load(String resourcePath) throws IOException {
        try (InputStream stream = getClass().getClassLoader().getResourceAsStream(resourcePath)) {
            if (stream == null) {
                throw new IOException("UI resource not found: " + resourcePath);
            }
            return mapper.readTree(stream);
        }
    }
}
