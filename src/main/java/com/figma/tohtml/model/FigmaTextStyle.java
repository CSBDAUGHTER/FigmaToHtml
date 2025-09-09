package com.figma.tohtml.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Optional;

/**
 * Represents Figma text styling using Java 17 record
 * 
 * @param fontFamily Font family name
 * @param fontWeight Font weight (100-900)
 * @param fontSize Font size in pixels
 * @param textAlignHorizontal Horizontal text alignment
 * @param textAlignVertical Vertical text alignment
 * @param letterSpacing Letter spacing in pixels
 * @param lineHeightPx Line height in pixels
 * @param lineHeightPercent Line height as percentage
 * @param textDecoration Text decoration (underline, strikethrough)
 * @param textCase Text case transformation
 * @param fills Text fill colors
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record FigmaTextStyle(
    @JsonProperty("fontFamily") String fontFamily,
    @JsonProperty("fontWeight") Double fontWeight,
    @JsonProperty("fontSize") Double fontSize,
    @JsonProperty("textAlignHorizontal") String textAlignHorizontal,
    @JsonProperty("textAlignVertical") String textAlignVertical,
    @JsonProperty("letterSpacing") Double letterSpacing,
    @JsonProperty("lineHeightPx") Double lineHeightPx,
    @JsonProperty("lineHeightPercent") Double lineHeightPercent,
    @JsonProperty("textDecoration") String textDecoration,
    @JsonProperty("textCase") String textCase,
    @JsonProperty("fills") java.util.List<FigmaFill> fills
) {
    
    /**
     * Compact constructor with defaults
     */
    public FigmaTextStyle {
        fontFamily = fontFamily != null ? fontFamily : "Inter, system-ui, sans-serif";
        fontSize = fontSize != null && fontSize > 0 ? fontSize : 14.0;
        fontWeight = fontWeight != null ? Math.max(100, Math.min(900, fontWeight)) : 400.0;
        fills = fills != null ? java.util.List.copyOf(fills) : java.util.List.of();
    }
    
    /**
     * Get font family with fallbacks
     */
    public String getFontFamilyWithFallbacks() {
        return switch (fontFamily.toLowerCase()) {
            case "inter" -> "Inter, -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif";
            case "roboto" -> "Roboto, -apple-system, BlinkMacSystemFont, 'Segoe UI', sans-serif";
            case "helvetica" -> "Helvetica, Arial, sans-serif";
            case "arial" -> "Arial, Helvetica, sans-serif";
            case "times" -> "Times, 'Times New Roman', serif";
            case "courier" -> "Courier, 'Courier New', monospace";
            default -> fontFamily + ", system-ui, sans-serif";
        };
    }
    
    /**
     * Convert font weight to CSS value
     */
    public String getCssFontWeight() {
        if (fontWeight == null) return "400";
        
        // Map common font weights
        return switch (fontWeight.intValue()) {
            case 100 -> "100"; // Thin
            case 200 -> "200"; // Extra Light
            case 300 -> "300"; // Light
            case 400 -> "400"; // Regular
            case 500 -> "500"; // Medium
            case 600 -> "600"; // Semi Bold
            case 700 -> "700"; // Bold
            case 800 -> "800"; // Extra Bold
            case 900 -> "900"; // Black
            default -> String.valueOf(fontWeight.intValue());
        };
    }
    
    /**
     * Convert text alignment to CSS
     */
    public String getCssTextAlign() {
        if (textAlignHorizontal == null) return "left";
        
        return switch (textAlignHorizontal.toUpperCase()) {
            case "LEFT" -> "left";
            case "CENTER" -> "center";
            case "RIGHT" -> "right";
            case "JUSTIFIED" -> "justify";
            default -> "left";
        };
    }
    
    /**
     * Convert text decoration to CSS
     */
    public Optional<String> getCssTextDecoration() {
        if (textDecoration == null) return Optional.empty();
        
        return switch (textDecoration.toUpperCase()) {
            case "UNDERLINE" -> Optional.of("underline");
            case "STRIKETHROUGH" -> Optional.of("line-through");
            default -> Optional.empty();
        };
    }
    
    /**
     * Convert text case to CSS
     */
    public Optional<String> getCssTextTransform() {
        if (textCase == null) return Optional.empty();
        
        return switch (textCase.toUpperCase()) {
            case "UPPER" -> Optional.of("uppercase");
            case "LOWER" -> Optional.of("lowercase");
            case "TITLE" -> Optional.of("capitalize");
            default -> Optional.empty();
        };
    }
    
    /**
     * Get line height as CSS value
     */
    public String getCssLineHeight() {
        if (lineHeightPx != null && fontSize != null && fontSize > 0) {
            double ratio = lineHeightPx / fontSize;
            return String.format("%.2f", ratio);
        } else if (lineHeightPercent != null) {
            return String.format("%.0f%%", lineHeightPercent);
        }
        return "1.5"; // Default line height
    }
    
    /**
     * Get letter spacing as CSS value
     */
    public Optional<String> getCssLetterSpacing() {
        if (letterSpacing == null || letterSpacing == 0) {
            return Optional.empty();
        }
        return Optional.of(String.format("%.2fpx", letterSpacing));
    }
    
    /**
     * Generate complete CSS for this text style
     */
    public String toCss() {
        var css = new StringBuilder();
        
        css.append("font-family: ").append(getFontFamilyWithFallbacks()).append(";\n");
        css.append("font-size: ").append(String.format("%.1fpx", fontSize)).append(";\n");
        css.append("font-weight: ").append(getCssFontWeight()).append(";\n");
        css.append("text-align: ").append(getCssTextAlign()).append(";\n");
        css.append("line-height: ").append(getCssLineHeight()).append(";\n");
        
        getCssLetterSpacing().ifPresent(spacing -> 
            css.append("letter-spacing: ").append(spacing).append(";\n"));
        
        getCssTextDecoration().ifPresent(decoration -> 
            css.append("text-decoration: ").append(decoration).append(";\n"));
        
        getCssTextTransform().ifPresent(transform -> 
            css.append("text-transform: ").append(transform).append(";\n"));
        
        // Add text color from fills
        if (!fills.isEmpty()) {
            var firstFill = fills.get(0);
            if (firstFill.color() != null) {
                css.append("color: ").append(firstFill.color().toCssRgba()).append(";\n");
            }
        }
        
        return css.toString();
    }
    
    /**
     * Check if this is a heading style based on font size and weight
     */
    public boolean isHeadingStyle() {
        return fontSize != null && fontSize >= 18 && 
               fontWeight != null && fontWeight >= 600;
    }
    
    /**
     * Get semantic HTML tag based on style characteristics
     */
    public String getSemanticTag() {
        if (!isHeadingStyle()) {
            return "span";
        }
        
        // Determine heading level based on font size
        if (fontSize >= 32) return "h1";
        if (fontSize >= 28) return "h2";
        if (fontSize >= 24) return "h3";
        if (fontSize >= 20) return "h4";
        if (fontSize >= 18) return "h5";
        return "h6";
    }
}
