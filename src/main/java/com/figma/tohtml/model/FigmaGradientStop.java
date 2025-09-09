package com.figma.tohtml.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Represents a gradient stop using Java 17 record
 * 
 * @param color Stop color
 * @param position Position along gradient (0.0 to 1.0)
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record FigmaGradientStop(
    @JsonProperty("color") FigmaColor color,
    @JsonProperty("position") double position
) {
    
    /**
     * Compact constructor with validation
     */
    public FigmaGradientStop {
        // Clamp position to valid range
        position = Math.max(0.0, Math.min(1.0, position));
        
        if (color == null) {
            color = FigmaColor.TRANSPARENT;
        }
    }
    
    /**
     * Create gradient stop
     */
    public static FigmaGradientStop of(FigmaColor color, double position) {
        return new FigmaGradientStop(color, position);
    }
    
    /**
     * Create gradient stop at start (0%)
     */
    public static FigmaGradientStop start(FigmaColor color) {
        return new FigmaGradientStop(color, 0.0);
    }
    
    /**
     * Create gradient stop at end (100%)
     */
    public static FigmaGradientStop end(FigmaColor color) {
        return new FigmaGradientStop(color, 1.0);
    }
    
    /**
     * Create gradient stop at middle (50%)
     */
    public static FigmaGradientStop middle(FigmaColor color) {
        return new FigmaGradientStop(color, 0.5);
    }
    
    /**
     * Get position as percentage
     */
    public double getPositionPercent() {
        return position * 100.0;
    }
    
    /**
     * Convert to CSS gradient stop
     */
    public String toCss() {
        return "%s %.1f%%".formatted(color.toCssRgba(), getPositionPercent());
    }
    
    /**
     * Convert to CSS gradient stop with custom opacity
     */
    public String toCss(double opacity) {
        var adjustedColor = new FigmaColor(
            color.r(), color.g(), color.b(), 
            color.a() * opacity
        );
        return "%s %.1f%%".formatted(adjustedColor.toCssRgba(), getPositionPercent());
    }
    
    /**
     * Check if this stop is at the start
     */
    public boolean isStart() {
        return position == 0.0;
    }
    
    /**
     * Check if this stop is at the end
     */
    public boolean isEnd() {
        return position == 1.0;
    }
    
    /**
     * Compare stops by position for sorting
     */
    public int compareByPosition(FigmaGradientStop other) {
        return Double.compare(this.position, other.position);
    }
}
