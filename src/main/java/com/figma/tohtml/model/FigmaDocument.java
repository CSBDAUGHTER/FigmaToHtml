package com.figma.tohtml.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;
import java.util.Map;
import java.util.Optional;

/**
 * Represents a complete Figma document with Java 17 features
 * 
 * @param document The root document node
 * @param components Map of component definitions
 * @param styles Map of style definitions
 * @param name Document name
 * @param lastModified Last modification timestamp
 * @param thumbnailUrl Optional thumbnail URL
 * @param version Document version
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record FigmaDocument(
    @JsonProperty("document") FigmaNode document,
    @JsonProperty("components") Map<String, FigmaComponent> components,
    @JsonProperty("styles") Map<String, FigmaStyle> styles,
    @JsonProperty("name") String name,
    @JsonProperty("lastModified") Instant lastModified,
    @JsonProperty("thumbnailUrl") String thumbnailUrl,
    @JsonProperty("version") String version
) {
    
    /**
     * Compact constructor with validation
     */
    public FigmaDocument {
        // Validate required fields
        if (name == null || name.isBlank()) {
            name = "Untitled Document";
        }
        
        // Ensure collections are not null
        components = components != null ? Map.copyOf(components) : Map.of();
        styles = styles != null ? Map.copyOf(styles) : Map.of();
    }
    
    /**
     * Get thumbnail URL as Optional
     */
    public Optional<String> thumbnailUrl() {
        return Optional.ofNullable(thumbnailUrl);
    }
    
    /**
     * Check if document has components
     */
    public boolean hasComponents() {
        return !components.isEmpty();
    }
    
    /**
     * Check if document has styles
     */
    public boolean hasStyles() {
        return !styles.isEmpty();
    }
    
    /**
     * Get component by ID
     */
    public Optional<FigmaComponent> getComponent(String id) {
        return Optional.ofNullable(components.get(id));
    }
    
    /**
     * Get style by ID
     */
    public Optional<FigmaStyle> getStyle(String id) {
        return Optional.ofNullable(styles.get(id));
    }
}
