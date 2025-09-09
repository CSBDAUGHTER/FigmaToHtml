package com.figma.tohtml.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;
import java.util.Optional;

/**
 * Represents a Figma fill using Java 17 record with enhanced gradient support
 * 
 * @param type Fill type (SOLID, GRADIENT_LINEAR, GRADIENT_RADIAL, etc.)
 * @param color Solid color (for SOLID fills)
 * @param opacity Fill opacity
 * @param visible Whether fill is visible
 * @param gradientStops Gradient stops (for gradient fills)
 * @param gradientTransform Gradient transformation matrix
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record FigmaFill(
    @JsonProperty("type") String type,
    @JsonProperty("color") FigmaColor color,
    @JsonProperty("opacity") Double opacity,
    @JsonProperty("visible") Boolean visible,
    @JsonProperty("gradientStops") List<FigmaGradientStop> gradientStops,
    @JsonProperty("gradientTransform") List<List<Double>> gradientTransform
) {
    
    /**
     * Compact constructor with defaults
     */
    public FigmaFill {
        type = type != null ? type : "SOLID";
        opacity = opacity != null ? Math.max(0.0, Math.min(1.0, opacity)) : 1.0;
        visible = visible != null ? visible : true;
        gradientStops = gradientStops != null ? List.copyOf(gradientStops) : List.of();
        gradientTransform = gradientTransform != null ? 
            gradientTransform.stream().map(List::copyOf).toList() : List.of();
    }
    
    /**
     * Fill type enumeration
     */
    public enum Type {
        SOLID,
        GRADIENT_LINEAR,
        GRADIENT_RADIAL,
        GRADIENT_ANGULAR,
        GRADIENT_DIAMOND,
        IMAGE,
        EMOJI
    }
    
    /**
     * Get fill type as enum
     */
    public Type getType() {
        try {
            return Type.valueOf(type);
        } catch (IllegalArgumentException e) {
            return Type.SOLID;
        }
    }
    
    /**
     * Check if fill is solid color
     */
    public boolean isSolid() {
        return "SOLID".equals(type);
    }
    
    /**
     * Check if fill is gradient
     */
    public boolean isGradient() {
        return type != null && type.startsWith("GRADIENT_");
    }
    
    /**
     * Check if fill is visible and has content
     */
    public boolean isEffective() {
        return visible && (isSolid() ? color != null : !gradientStops.isEmpty());
    }
    
    /**
     * Get effective opacity (combines fill opacity with color alpha)
     */
    public double getEffectiveOpacity() {
        if (!visible) return 0.0;
        
        double baseOpacity = opacity;
        if (isSolid() && color != null) {
            baseOpacity *= color.a();
        }
        return baseOpacity;
    }
    
    /**
     * Convert to CSS background value
     */
    public Optional<String> toCssBackground() {
        if (!isEffective()) {
            return Optional.empty();
        }
        
        return switch (getType()) {
            case SOLID -> {
                if (color == null) yield Optional.empty();
                
                var effectiveColor = new FigmaColor(
                    color.r(), color.g(), color.b(), 
                    color.a() * opacity
                );
                yield Optional.of(effectiveColor.toCssRgba());
            }
            
            case GRADIENT_LINEAR -> {
                if (gradientStops.isEmpty()) yield Optional.empty();
                yield Optional.of(generateLinearGradient());
            }
            
            case GRADIENT_RADIAL -> {
                if (gradientStops.isEmpty()) yield Optional.empty();
                yield Optional.of(generateRadialGradient());
            }
            
            case GRADIENT_ANGULAR -> {
                if (gradientStops.isEmpty()) yield Optional.empty();
                yield Optional.of(generateConicGradient());
            }
            
            default -> Optional.empty();
        };
    }
    
    /**
     * Generate CSS linear gradient
     */
    private String generateLinearGradient() {
        double angle = calculateGradientAngle();
        String stops = generateGradientStops();
        return "linear-gradient(%.1fdeg, %s)".formatted(angle, stops);
    }
    
    /**
     * Generate CSS radial gradient
     */
    private String generateRadialGradient() {
        String stops = generateGradientStops();
        return "radial-gradient(circle, %s)".formatted(stops);
    }
    
    /**
     * Generate CSS conic gradient
     */
    private String generateConicGradient() {
        String stops = generateGradientStops();
        return "conic-gradient(%s)".formatted(stops);
    }
    
    /**
     * Calculate gradient angle from transform matrix
     */
    private double calculateGradientAngle() {
        if (gradientTransform.isEmpty() || gradientTransform.get(0).size() < 2) {
            return 0.0; // Default to horizontal
        }
        
        // Extract rotation from transformation matrix
        double a = gradientTransform.get(0).get(0);
        double b = gradientTransform.get(0).get(1);
        
        // Calculate angle in degrees
        double angle = Math.toDegrees(Math.atan2(b, a));
        return (angle + 360) % 360; // Normalize to 0-360 degrees
    }
    
    /**
     * Generate CSS gradient stops
     */
    private String generateGradientStops() {
        return gradientStops.stream()
            .map(stop -> {
                var stopColor = stop.color();
                if (stopColor == null) return "";
                
                // Apply fill opacity to stop color
                var effectiveColor = new FigmaColor(
                    stopColor.r(), stopColor.g(), stopColor.b(),
                    stopColor.a() * opacity
                );
                
                double position = stop.position() * 100;
                return "%s %.1f%%".formatted(effectiveColor.toCssRgba(), position);
            })
            .filter(stop -> !stop.isEmpty())
            .reduce((a, b) -> a + ", " + b)
            .orElse("transparent");
    }
    
    /**
     * Create solid fill
     */
    public static FigmaFill solid(FigmaColor color) {
        return new FigmaFill("SOLID", color, 1.0, true, List.of(), List.of());
    }
    
    /**
     * Create solid fill with opacity
     */
    public static FigmaFill solid(FigmaColor color, double opacity) {
        return new FigmaFill("SOLID", color, opacity, true, List.of(), List.of());
    }
    
    /**
     * Create linear gradient fill
     */
    public static FigmaFill linearGradient(List<FigmaGradientStop> stops) {
        return new FigmaFill("GRADIENT_LINEAR", null, 1.0, true, stops, List.of());
    }
    
    /**
     * Create invisible/transparent fill
     */
    public static FigmaFill transparent() {
        return new FigmaFill("SOLID", FigmaColor.TRANSPARENT, 0.0, false, List.of(), List.of());
    }
}
