package com.figma.tohtml.service;

import com.figma.tohtml.model.FigmaDocument;
import com.figma.tohtml.model.FigmaNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Service for generating HTML from Figma documents
 */
public class HtmlGeneratorService {
    
    private static final Logger logger = LoggerFactory.getLogger(HtmlGeneratorService.class);
    
    public String generateHtml(FigmaDocument document, String css) {
        logger.info("🔧 Generating HTML for document: {}", document.name());
        
        var html = new StringBuilder();
        
        // HTML5 document structure
        html.append("""
            <!DOCTYPE html>
            <html lang="en">
            <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <meta name="generator" content="Figma to HTML Converter">
                <title>%s</title>
                <style>
            %s
                </style>
            </head>
            <body>
            """.formatted(escapeHtml(document.name()), css));
        
        // Generate body content
        if (document.document() != null) {
            generateNodeHtml(document.document(), html, 1);
        } else {
            html.append("    <div class=\"figma-placeholder\">\n");
            html.append("        <p>No content found in Figma document</p>\n");
            html.append("    </div>\n");
        }
        
        html.append("""
            </body>
            </html>
            """);
        
        var result = html.toString();
        logger.info("✅ Generated {} characters of HTML", result.length());
        
        return result;
    }
    
    private void generateNodeHtml(FigmaNode node, StringBuilder html, int depth) {
        if (!node.isVisible()) {
            return;
        }
        
        var tagName = determineHtmlTag(node);
        var className = generateClassName(node);
        var indent = "    ".repeat(depth);
        
        // Opening tag
        html.append(indent).append("<").append(tagName);
        html.append(" class=\"figma-").append(className).append("\"");
        html.append(" data-figma-id=\"").append(node.id()).append("\"");
        html.append(" data-figma-type=\"").append(node.type()).append("\"");
        html.append(">\n");
        
        // Content
        if (node.isTextNode()) {
            node.getTextContent().ifPresent(text -> {
                html.append(indent).append("    ").append(escapeHtml(text)).append("\n");
            });
        }
        
        // Process children
        if (node.hasChildren()) {
            node.children().forEach(child -> 
                generateNodeHtml(child, html, depth + 1));
        }
        
        // Closing tag
        html.append(indent).append("</").append(tagName).append(">\n");
    }
    
    private String determineHtmlTag(FigmaNode node) {
        return switch (node.type()) {
            case "TEXT" -> {
                if (node.getTextStyle().isPresent()) {
                    yield node.getTextStyle().get().getSemanticTag();
                }
                yield "span";
            }
            case "FRAME" -> "div";
            case "GROUP" -> "div";
            case "COMPONENT", "INSTANCE" -> "div";
            case "RECTANGLE" -> "div";
            case "ELLIPSE" -> "div";
            default -> "div";
        };
    }
    
    private String generateClassName(FigmaNode node) {
        var baseName = node.name() != null ? node.name() : node.type();
        return sanitizeClassName(baseName);
    }
    
    private String sanitizeClassName(String name) {
        return name.toLowerCase()
                  .replaceAll("[^a-z0-9]", "-")
                  .replaceAll("-+", "-")
                  .replaceAll("^-|-$", "");
    }
    
    private String escapeHtml(String text) {
        if (text == null) return "";
        
        return text.replace("&", "&amp;")
                  .replace("<", "&lt;")
                  .replace(">", "&gt;")
                  .replace("\"", "&quot;")
                  .replace("'", "&#39;");
    }
}