package com.figma.tohtml.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Represents a Figma visual effect using Java 17 record
 * 
 * @param type Effect type (DROP_SHADOW, INNER_SHADOW, LAYER_BLUR, BACKGROUND_BLUR)
 * @param visible Whether effect is visible
 * @param radius Blur radius
 * @param color Effect color
 * @param offset Shadow offset
 * @param spread Shadow spread
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record FigmaEffect(
    @JsonProperty("type") String type,
    @JsonProperty("visible") Boolean visible,
    @JsonProperty("radius") Double radius,
    @JsonProperty("color") FigmaColor color,
    @JsonProperty("offset") FigmaOffset offset,
    @JsonProperty("spread") Double spread
) {
    
    /**
     * Compact constructor with defaults
     */
    public FigmaEffect {
        visible = visible != null ? visible : true;
        radius = radius != null ? Math.max(0.0, radius) : 0.0;
        spread = spread != null ? spread : 0.0;
        if (offset == null) {
            offset = new FigmaOffset(0.0, 0.0);
        }
    }
    
    /**
     * Check if effect is visible and has impact
     */
    public boolean isEffective() {
        return visible && radius > 0;
    }
    
    /**
     * Convert to CSS box-shadow
     */
    public String toCssBoxShadow() {
        if (!isEffective() || !"DROP_SHADOW".equals(type)) {
            return "";
        }
        
        String colorValue = color != null ? color.toCssRgba() : "rgba(0,0,0,0.25)";
        double x = offset != null ? offset.x() : 0.0;
        double y = offset != null ? offset.y() : 0.0;
        
        if (spread != null && spread > 0) {
            return "%.1fpx %.1fpx %.1fpx %.1fpx %s".formatted(x, y, radius, spread, colorValue);
        } else {
            return "%.1fpx %.1fpx %.1fpx %s".formatted(x, y, radius, colorValue);
        }
    }
    
    /**
     * Convert to CSS filter blur
     */
    public String toCssFilter() {
        if (!isEffective()) return "";
        
        return switch (type) {
            case "LAYER_BLUR" -> "blur(%.1fpx)".formatted(radius);
            case "BACKGROUND_BLUR" -> "backdrop-filter: blur(%.1fpx)".formatted(radius);
            default -> "";
        };
    }
}

/**
 * Represents an effect offset
 */
@JsonIgnoreProperties(ignoreUnknown = true)
record FigmaOffset(
    @JsonProperty("x") double x,
    @JsonProperty("y") double y
) {}
