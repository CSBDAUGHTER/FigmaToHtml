package com.figma.tohtml.service;

import com.figma.tohtml.model.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.stream.Collectors;

/**
 * Service for extracting CSS styles from Figma documents
 */
public class StyleExtractorService {
    
    private static final Logger logger = LoggerFactory.getLogger(StyleExtractorService.class);
    
    public String extractStyles(FigmaDocument document) {
        logger.info("🎨 Extracting styles from Figma document: {}", document.name());
        
        var cssBuilder = new StringBuilder();
        
        // Add base styles
        addBaseStyles(cssBuilder);
        
        // Extract styles from document tree
        if (document.document() != null) {
            extractNodeStyles(document.document(), cssBuilder, "");
        }
        
        var css = cssBuilder.toString();
        logger.info("✅ Generated {} lines of CSS", css.split("\n").length);
        
        return css;
    }
    
    private void addBaseStyles(StringBuilder css) {
        css.append("""
            /* Figma to HTML - Base Styles */
            *, *::before, *::after {
              box-sizing: border-box;
              margin: 0;
              padding: 0;
            }
            
            body {
              font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 
                           'Helvetica Neue', Arial, sans-serif;
              line-height: 1.5;
              -webkit-font-smoothing: antialiased;
              -moz-osx-font-smoothing: grayscale;
            }
            
            .figma-frame {
              position: relative;
              overflow: hidden;
            }
            
            .figma-auto-layout {
              display: flex;
            }
            
            """);
    }
    
    private void extractNodeStyles(FigmaNode node, StringBuilder css, String prefix) {
        var className = generateClassName(node, prefix);
        var selector = ".figma-" + className;
        
        css.append("/* ").append(node.type()).append(": ").append(node.name()).append(" */\n");
        css.append(selector).append(" {\n");
        
        // Extract positioning and layout
        extractPositioning(node, css);
        extractLayout(node, css);
        
        // Extract visual styles
        extractBackground(node, css);
        extractBorders(node, css);
        
        // Extract text styles for text nodes
        if (node.isTextNode()) {
            extractTextStyles(node, css);
        }
        
        css.append("}\n\n");
        
        // Process children
        if (node.hasChildren()) {
            node.children().forEach(child -> 
                extractNodeStyles(child, css, className));
        }
    }
    
    private void extractPositioning(FigmaNode node, StringBuilder css) {
        node.getBoundingBox().ifPresent(bbox -> {
            css.append("  position: absolute;\n");
            css.append("  left: ").append(String.format("%.2fpx", bbox.x())).append(";\n");
            css.append("  top: ").append(String.format("%.2fpx", bbox.y())).append(";\n");
            css.append("  width: ").append(String.format("%.2fpx", bbox.width())).append(";\n");
            css.append("  height: ").append(String.format("%.2fpx", bbox.height())).append(";\n");
        });
        
        if (node.opacity() != null && node.opacity() < 1.0) {
            css.append("  opacity: ").append(String.format("%.3f", node.opacity())).append(";\n");
        }
    }
    
    private void extractLayout(FigmaNode node, StringBuilder css) {
        if (node.hasAutoLayout()) {
            css.append("  display: flex;\n");
            
            switch (node.layoutMode()) {
                case "HORIZONTAL" -> css.append("  flex-direction: row;\n");
                case "VERTICAL" -> css.append("  flex-direction: column;\n");
            }
            
            if (node.itemSpacing() != null && node.itemSpacing() > 0) {
                css.append("  gap: ").append(String.format("%.1fpx", node.itemSpacing())).append(";\n");
            }
        }
        
        var padding = node.getPadding();
        if (padding.hasAnyPadding()) {
            css.append("  padding: ").append(padding.toCss()).append(";\n");
        }
        
        if (node.cornerRadius() != null && node.cornerRadius() > 0) {
            css.append("  border-radius: ").append(String.format("%.1fpx", node.cornerRadius())).append(";\n");
        }
        
        if (node.clipsContent() != null && node.clipsContent()) {
            css.append("  overflow: hidden;\n");
        }
    }
    
    private void extractBackground(FigmaNode node, StringBuilder css) {
        if (node.fills() != null && !node.fills().isEmpty()) {
            var backgrounds = node.fills().stream()
                .filter(fill -> fill.visible())
                .map(fill -> fill.toCssBackground())
                .filter(bg -> bg.isPresent())
                .map(bg -> bg.get())
                .collect(Collectors.joining(", "));
            
            if (!backgrounds.isEmpty()) {
                css.append("  background: ").append(backgrounds).append(";\n");
            }
        }
    }
    
    private void extractBorders(FigmaNode node, StringBuilder css) {
        if (node.strokes() != null && !node.strokes().isEmpty() && 
            node.strokeWeight() != null && node.strokeWeight() > 0) {
            
            var stroke = node.strokes().get(0);
            if (stroke.isEffective()) {
                css.append("  border: ")
                   .append(String.format("%.1fpx", node.strokeWeight()))
                   .append(" solid ")
                   .append(stroke.toCssBorderColor())
                   .append(";\n");
            }
        }
    }
    
    private void extractTextStyles(FigmaNode node, StringBuilder css) {
        node.getTextStyle().ifPresent(textStyle -> {
            css.append("  ").append(textStyle.toCss().replace("\n", "\n  "));
        });
    }
    
    private String generateClassName(FigmaNode node, String prefix) {
        var baseName = node.name() != null ? node.name() : node.type();
        var sanitized = sanitizeClassName(baseName);
        
        return prefix.isEmpty() ? sanitized : prefix + "__" + sanitized;
    }
    
    private String sanitizeClassName(String name) {
        return name.toLowerCase()
                  .replaceAll("[^a-z0-9]", "-")
                  .replaceAll("-+", "-")
                  .replaceAll("^-|-$", "");
    }
}