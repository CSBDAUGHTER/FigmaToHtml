package com.figma.tohtml.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Represents a Figma color using Java 17 record with enhanced color utilities
 * 
 * @param r Red component (0.0 to 1.0)
 * @param g Green component (0.0 to 1.0)
 * @param b Blue component (0.0 to 1.0)
 * @param a Alpha component (0.0 to 1.0)
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record FigmaColor(
    @JsonProperty("r") double r,
    @JsonProperty("g") double g,
    @JsonProperty("b") double b,
    @JsonProperty("a") double a
) {
    
    /**
     * Compact constructor with validation and clamping
     */
    public FigmaColor {
        // Clamp values to valid range [0.0, 1.0]
        r = Math.max(0.0, Math.min(1.0, r));
        g = Math.max(0.0, Math.min(1.0, g));
        b = Math.max(0.0, Math.min(1.0, b));
        a = Math.max(0.0, Math.min(1.0, a));
    }
    
    /**
     * Create opaque color
     */
    public static FigmaColor rgb(double r, double g, double b) {
        return new FigmaColor(r, g, b, 1.0);
    }
    
    /**
     * Create color from 0-255 RGB values
     */
    public static FigmaColor fromRgb255(int r, int g, int b) {
        return new FigmaColor(r / 255.0, g / 255.0, b / 255.0, 1.0);
    }
    
    /**
     * Create color from 0-255 RGBA values
     */
    public static FigmaColor fromRgba255(int r, int g, int b, int a) {
        return new FigmaColor(r / 255.0, g / 255.0, b / 255.0, a / 255.0);
    }
    
    /**
     * Create color from hex string
     */
    public static FigmaColor fromHex(String hex) {
        if (hex == null || hex.isBlank()) {
            return new FigmaColor(0, 0, 0, 1);
        }
        
        // Remove # if present
        hex = hex.startsWith("#") ? hex.substring(1) : hex;
        
        return switch (hex.length()) {
            case 3 -> { // RGB
                int r = Integer.parseInt(hex.substring(0, 1).repeat(2), 16);
                int g = Integer.parseInt(hex.substring(1, 2).repeat(2), 16);
                int b = Integer.parseInt(hex.substring(2, 3).repeat(2), 16);
                yield fromRgb255(r, g, b);
            }
            case 6 -> { // RRGGBB
                int r = Integer.parseInt(hex.substring(0, 2), 16);
                int g = Integer.parseInt(hex.substring(2, 4), 16);
                int b = Integer.parseInt(hex.substring(4, 6), 16);
                yield fromRgb255(r, g, b);
            }
            case 8 -> { // RRGGBBAA
                int r = Integer.parseInt(hex.substring(0, 2), 16);
                int g = Integer.parseInt(hex.substring(2, 4), 16);
                int b = Integer.parseInt(hex.substring(4, 6), 16);
                int a = Integer.parseInt(hex.substring(6, 8), 16);
                yield fromRgba255(r, g, b, a);
            }
            default -> new FigmaColor(0, 0, 0, 1);
        };
    }
    
    /**
     * Convert to CSS rgba() format
     */
    public String toCssRgba() {
        int red = (int) Math.round(r * 255);
        int green = (int) Math.round(g * 255);
        int blue = (int) Math.round(b * 255);
        return "rgba(%d, %d, %d, %.3f)".formatted(red, green, blue, a);
    }
    
    /**
     * Convert to CSS hex format
     */
    public String toCssHex() {
        int red = (int) Math.round(r * 255);
        int green = (int) Math.round(g * 255);
        int blue = (int) Math.round(b * 255);
        return "#%02x%02x%02x".formatted(red, green, blue);
    }
    
    /**
     * Convert to CSS hex format with alpha
     */
    public String toCssHexa() {
        int red = (int) Math.round(r * 255);
        int green = (int) Math.round(g * 255);
        int blue = (int) Math.round(b * 255);
        int alpha = (int) Math.round(a * 255);
        return "#%02x%02x%02x%02x".formatted(red, green, blue, alpha);
    }
    
    /**
     * Convert to CSS hsl() format
     */
    public String toCssHsl() {
        var hsl = toHsl();
        return "hsl(%.0f, %.0f%%, %.0f%%)".formatted(hsl.h(), hsl.s() * 100, hsl.l() * 100);
    }
    
    /**
     * Convert to CSS hsla() format
     */
    public String toCssHsla() {
        var hsl = toHsl();
        return "hsla(%.0f, %.0f%%, %.0f%%, %.3f)".formatted(hsl.h(), hsl.s() * 100, hsl.l() * 100, a);
    }
    
    /**
     * Convert RGB to HSL
     */
    public HSL toHsl() {
        double max = Math.max(r, Math.max(g, b));
        double min = Math.min(r, Math.min(g, b));
        double delta = max - min;
        
        // Lightness
        double l = (max + min) / 2.0;
        
        if (delta == 0) {
            return new HSL(0, 0, l); // Achromatic
        }
        
        // Saturation
        double s = l > 0.5 ? delta / (2.0 - max - min) : delta / (max + min);
        
        // Hue
        double h = 0;
        if (max == r) {
            h = ((g - b) / delta + (g < b ? 6 : 0)) / 6.0;
        } else if (max == g) {
            h = ((b - r) / delta + 2) / 6.0;
        } else if (max == b) {
            h = ((r - g) / delta + 4) / 6.0;
        }
        
        return new HSL(h * 360, s, l);
    }
    
    /**
     * Check if color is transparent
     */
    public boolean isTransparent() {
        return a == 0.0;
    }
    
    /**
     * Check if color is opaque
     */
    public boolean isOpaque() {
        return a == 1.0;
    }
    
    /**
     * Get luminance for accessibility calculations
     */
    public double getLuminance() {
        // Convert to linear RGB
        double rLinear = r <= 0.03928 ? r / 12.92 : Math.pow((r + 0.055) / 1.055, 2.4);
        double gLinear = g <= 0.03928 ? g / 12.92 : Math.pow((g + 0.055) / 1.055, 2.4);
        double bLinear = b <= 0.03928 ? b / 12.92 : Math.pow((b + 0.055) / 1.055, 2.4);
        
        return 0.2126 * rLinear + 0.7152 * gLinear + 0.0722 * bLinear;
    }
    
    /**
     * Calculate contrast ratio with another color
     */
    public double getContrastRatio(FigmaColor other) {
        double l1 = this.getLuminance();
        double l2 = other.getLuminance();
        double lighter = Math.max(l1, l2);
        double darker = Math.min(l1, l2);
        return (lighter + 0.05) / (darker + 0.05);
    }
    
    /**
     * HSL color representation
     */
    public record HSL(double h, double s, double l) {}
    
    /**
     * Common color constants
     */
    public static final FigmaColor BLACK = new FigmaColor(0, 0, 0, 1);
    public static final FigmaColor WHITE = new FigmaColor(1, 1, 1, 1);
    public static final FigmaColor TRANSPARENT = new FigmaColor(0, 0, 0, 0);
    public static final FigmaColor RED = new FigmaColor(1, 0, 0, 1);
    public static final FigmaColor GREEN = new FigmaColor(0, 1, 0, 1);
    public static final FigmaColor BLUE = new FigmaColor(0, 0, 1, 1);
}
