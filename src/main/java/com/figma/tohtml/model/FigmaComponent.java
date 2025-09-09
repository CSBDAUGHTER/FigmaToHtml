package com.figma.tohtml.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Represents a Figma component using Java 17 record
 * 
 * @param key Component key/ID
 * @param name Component name
 * @param description Component description
 * @param document Component document node
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record FigmaComponent(
    @JsonProperty("key") String key,
    @JsonProperty("name") String name,
    @JsonProperty("description") String description,
    @JsonProperty("document") FigmaNode document
) {
    
    /**
     * Compact constructor with validation
     */
    public FigmaComponent {
        if (key == null || key.isBlank()) {
            throw new IllegalArgumentException("Component key cannot be null or blank");
        }
        name = name != null ? name : "Unnamed Component";
        description = description != null ? description : "";
    }
}
