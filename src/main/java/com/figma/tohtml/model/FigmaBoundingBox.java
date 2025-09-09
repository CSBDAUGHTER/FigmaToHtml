package com.figma.tohtml.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Represents a Figma bounding box using Java 17 record
 * 
 * @param x X coordinate
 * @param y Y coordinate
 * @param width Width dimension
 * @param height Height dimension
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record FigmaBoundingBox(
    @JsonProperty("x") double x,
    @JsonProperty("y") double y,
    @JsonProperty("width") double width,
    @JsonProperty("height") double height
) {
    
    /**
     * Compact constructor with validation
     */
    public FigmaBoundingBox {
        if (width < 0) {
            throw new IllegalArgumentException("Width cannot be negative: " + width);
        }
        if (height < 0) {
            throw new IllegalArgumentException("Height cannot be negative: " + height);
        }
    }
    
    /**
     * Create bounding box from top-left and bottom-right points
     */
    public static FigmaBoundingBox fromPoints(double x1, double y1, double x2, double y2) {
        double x = Math.min(x1, x2);
        double y = Math.min(y1, y2);
        double width = Math.abs(x2 - x1);
        double height = Math.abs(y2 - y1);
        return new FigmaBoundingBox(x, y, width, height);
    }
    
    /**
     * Get right edge coordinate
     */
    public double right() {
        return x + width;
    }
    
    /**
     * Get bottom edge coordinate
     */
    public double bottom() {
        return y + height;
    }
    
    /**
     * Get center X coordinate
     */
    public double centerX() {
        return x + width / 2.0;
    }
    
    /**
     * Get center Y coordinate
     */
    public double centerY() {
        return y + height / 2.0;
    }
    
    /**
     * Get area
     */
    public double area() {
        return width * height;
    }
    
    /**
     * Get aspect ratio (width / height)
     */
    public double aspectRatio() {
        return height != 0 ? width / height : Double.POSITIVE_INFINITY;
    }
    
    /**
     * Check if point is inside bounding box
     */
    public boolean contains(double px, double py) {
        return px >= x && px <= right() && py >= y && py <= bottom();
    }
    
    /**
     * Check if this bounding box intersects with another
     */
    public boolean intersects(FigmaBoundingBox other) {
        return !(right() < other.x || other.right() < x || 
                bottom() < other.y || other.bottom() < y);
    }
    
    /**
     * Get intersection with another bounding box
     */
    public FigmaBoundingBox intersection(FigmaBoundingBox other) {
        if (!intersects(other)) {
            return new FigmaBoundingBox(0, 0, 0, 0);
        }
        
        double left = Math.max(x, other.x);
        double top = Math.max(y, other.y);
        double right = Math.min(right(), other.right());
        double bottom = Math.min(bottom(), other.bottom());
        
        return new FigmaBoundingBox(left, top, right - left, bottom - top);
    }
    
    /**
     * Get union with another bounding box
     */
    public FigmaBoundingBox union(FigmaBoundingBox other) {
        double left = Math.min(x, other.x);
        double top = Math.min(y, other.y);
        double right = Math.max(right(), other.right());
        double bottom = Math.max(bottom(), other.bottom());
        
        return new FigmaBoundingBox(left, top, right - left, bottom - top);
    }
    
    /**
     * Scale bounding box by factor
     */
    public FigmaBoundingBox scale(double factor) {
        return new FigmaBoundingBox(
            x * factor,
            y * factor,
            width * factor,
            height * factor
        );
    }
    
    /**
     * Translate bounding box by offset
     */
    public FigmaBoundingBox translate(double dx, double dy) {
        return new FigmaBoundingBox(x + dx, y + dy, width, height);
    }
    
    /**
     * Expand bounding box by margin
     */
    public FigmaBoundingBox expand(double margin) {
        return new FigmaBoundingBox(
            x - margin,
            y - margin,
            width + 2 * margin,
            height + 2 * margin
        );
    }
    
    /**
     * Convert to CSS position and size properties
     */
    public String toCssPosition() {
        return """
            position: absolute;
            left: %.2fpx;
            top: %.2fpx;
            width: %.2fpx;
            height: %.2fpx;
            """.formatted(x, y, width, height);
    }
    
    /**
     * Check if bounding box is empty (zero area)
     */
    public boolean isEmpty() {
        return width == 0 || height == 0;
    }
    
    /**
     * Check if bounding box is square
     */
    public boolean isSquare() {
        return Math.abs(width - height) < 1e-6;
    }
}
