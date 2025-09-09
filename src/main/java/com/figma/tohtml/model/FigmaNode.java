package com.figma.tohtml.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;
import java.util.Optional;

/**
 * Represents a Figma node using Java 17 record with comprehensive properties
 * 
 * @param id Unique node identifier
 * @param name Node name
 * @param type Node type (FRAME, TEXT, RECTANGLE, etc.)
 * @param visible Whether the node is visible
 * @param children List of child nodes
 * @param absoluteBoundingBox Absolute positioning and dimensions
 * @param constraints Layout constraints
 * @param fills Fill styles
 * @param strokes Stroke styles
 * @param strokeWeight Stroke thickness
 * @param cornerRadius Border radius
 * @param characters Text content (for TEXT nodes)
 * @param style Text styling (for TEXT nodes)
 * @param layoutMode Layout direction (HORIZONTAL, VERTICAL, NONE)
 * @param primaryAxisSizingMode Primary axis sizing behavior
 * @param counterAxisSizingMode Counter axis sizing behavior
 * @param primaryAxisAlignItems Primary axis alignment
 * @param counterAxisAlignItems Counter axis alignment
 * @param paddingLeft Left padding
 * @param paddingRight Right padding
 * @param paddingTop Top padding
 * @param paddingBottom Bottom padding
 * @param itemSpacing Gap between items
 * @param effects Visual effects (shadows, blurs)
 * @param opacity Node opacity
 * @param blendMode Blend mode
 * @param isMask Whether node is a mask
 * @param clipsContent Whether node clips its content
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record FigmaNode(
    @JsonProperty("id") String id,
    @JsonProperty("name") String name,
    @JsonProperty("type") String type,
    @JsonProperty("visible") Boolean visible,
    @JsonProperty("children") List<FigmaNode> children,
    @JsonProperty("absoluteBoundingBox") FigmaBoundingBox absoluteBoundingBox,
    @JsonProperty("constraints") FigmaConstraints constraints,
    @JsonProperty("fills") List<FigmaFill> fills,
    @JsonProperty("strokes") List<FigmaStroke> strokes,
    @JsonProperty("strokeWeight") Double strokeWeight,
    @JsonProperty("cornerRadius") Double cornerRadius,
    @JsonProperty("characters") String characters,
    @JsonProperty("style") FigmaTextStyle style,
    @JsonProperty("layoutMode") String layoutMode,
    @JsonProperty("primaryAxisSizingMode") String primaryAxisSizingMode,
    @JsonProperty("counterAxisSizingMode") String counterAxisSizingMode,
    @JsonProperty("primaryAxisAlignItems") String primaryAxisAlignItems,
    @JsonProperty("counterAxisAlignItems") String counterAxisAlignItems,
    @JsonProperty("paddingLeft") Double paddingLeft,
    @JsonProperty("paddingRight") Double paddingRight,
    @JsonProperty("paddingTop") Double paddingTop,
    @JsonProperty("paddingBottom") Double paddingBottom,
    @JsonProperty("itemSpacing") Double itemSpacing,
    @JsonProperty("effects") List<FigmaEffect> effects,
    @JsonProperty("opacity") Double opacity,
    @JsonProperty("blendMode") String blendMode,
    @JsonProperty("isMask") Boolean isMask,
    @JsonProperty("clipsContent") Boolean clipsContent
) {
    
    /**
     * Compact constructor with defaults and validation
     */
    public FigmaNode {
        // Set defaults for null values
        visible = visible != null ? visible : true;
        children = children != null ? List.copyOf(children) : List.of();
        fills = fills != null ? List.copyOf(fills) : List.of();
        strokes = strokes != null ? List.copyOf(strokes) : List.of();
        effects = effects != null ? List.copyOf(effects) : List.of();
        opacity = opacity != null ? opacity : 1.0;
        isMask = isMask != null ? isMask : false;
        clipsContent = clipsContent != null ? clipsContent : false;
        
        // Validate required fields
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Node ID cannot be null or blank");
        }
        if (type == null || type.isBlank()) {
            throw new IllegalArgumentException("Node type cannot be null or blank");
        }
    }
    
    /**
     * Check if node is visible
     */
    public boolean isVisible() {
        return visible;
    }
    
    /**
     * Check if node has children
     */
    public boolean hasChildren() {
        return !children.isEmpty();
    }
    
    /**
     * Check if node is a text node
     */
    public boolean isTextNode() {
        return "TEXT".equals(type);
    }
    
    /**
     * Check if node is a frame
     */
    public boolean isFrame() {
        return "FRAME".equals(type);
    }
    
    /**
     * Check if node has auto-layout
     */
    public boolean hasAutoLayout() {
        return layoutMode != null && !"NONE".equals(layoutMode);
    }
    
    /**
     * Get text content as Optional
     */
    public Optional<String> getTextContent() {
        return Optional.ofNullable(characters);
    }
    
    /**
     * Get bounding box as Optional
     */
    public Optional<FigmaBoundingBox> getBoundingBox() {
        return Optional.ofNullable(absoluteBoundingBox);
    }
    
    /**
     * Get text style as Optional
     */
    public Optional<FigmaTextStyle> getTextStyle() {
        return Optional.ofNullable(style);
    }
    
    /**
     * Get corner radius with default
     */
    public double getCornerRadiusOrDefault(double defaultValue) {
        return cornerRadius != null ? cornerRadius : defaultValue;
    }
    
    /**
     * Get stroke weight with default
     */
    public double getStrokeWeightOrDefault(double defaultValue) {
        return strokeWeight != null ? strokeWeight : defaultValue;
    }
    
    /**
     * Get padding values as record
     */
    public Padding getPadding() {
        return new Padding(
            paddingTop != null ? paddingTop : 0.0,
            paddingRight != null ? paddingRight : 0.0,
            paddingBottom != null ? paddingBottom : 0.0,
            paddingLeft != null ? paddingLeft : 0.0
        );
    }
    
    /**
     * Padding record for convenient access
     */
    public record Padding(double top, double right, double bottom, double left) {
        public boolean hasAnyPadding() {
            return top > 0 || right > 0 || bottom > 0 || left > 0;
        }
        
        public String toCss() {
            if (top == right && right == bottom && bottom == left) {
                return top + "px";
            } else if (top == bottom && left == right) {
                return top + "px " + right + "px";
            } else {
                return top + "px " + right + "px " + bottom + "px " + left + "px";
            }
        }
    }
}
