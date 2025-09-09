package com.figma.tohtml.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Represents a Figma style using Java 17 record
 * 
 * @param key Style key/ID
 * @param name Style name
 * @param description Style description
 * @param styleType Style type (FILL, TEXT, EFFECT, GRID)
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record FigmaStyle(
    @JsonProperty("key") String key,
    @JsonProperty("name") String name,
    @JsonProperty("description") String description,
    @JsonProperty("styleType") String styleType
) {
    
    /**
     * Compact constructor with validation
     */
    public FigmaStyle {
        if (key == null || key.isBlank()) {
            throw new IllegalArgumentException("Style key cannot be null or blank");
        }
        name = name != null ? name : "Unnamed Style";
        description = description != null ? description : "";
        styleType = styleType != null ? styleType : "FILL";
    }
}
