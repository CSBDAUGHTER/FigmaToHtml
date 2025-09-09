package com.figma.tohtml.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.figma.tohtml.model.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.List;
import java.util.Map;

/**
 * Utility class for generating sample Figma documents for testing and demonstration
 */
public class SampleFigmaGenerator {
    
    public static void main(String[] args) throws IOException {
        var generator = new SampleFigmaGenerator();
        var sampleDocument = generator.createSampleDocument();
        generator.saveToFile(sampleDocument, "sample-figma.json");
        System.out.println("✅ Sample Figma document generated: sample-figma.json");
    }
    
    /**
     * Create a comprehensive sample Figma document
     */
    public FigmaDocument createSampleDocument() {
        // Create sample text node
        var titleTextStyle = new FigmaTextStyle(
            "Inter",
            700.0,
            32.0,
            "LEFT",
            "CENTER",
            0.0,
            38.0,
            null,
            null,
            null,
            List.of(FigmaFill.solid(new FigmaColor(0.1, 0.1, 0.1, 1.0)))
        );
        
        var titleNode = new FigmaNode(
            "title-1",
            "Main Title",
            "TEXT",
            true,
            List.of(),
            new FigmaBoundingBox(50, 50, 300, 40),
            new FigmaConstraints("TOP", "LEFT"),
            List.of(),
            List.of(),
            null,
            null,
            "Welcome to Figma to HTML",
            titleTextStyle,
            null, null, null, null, null,
            null, null, null, null, null,
            List.of(),
            1.0,
            null,
            false,
            false
        );
        
        // Create sample button
        var buttonFill = FigmaFill.solid(new FigmaColor(0.2, 0.6, 1.0, 1.0));
        var buttonNode = new FigmaNode(
            "button-1",
            "Primary Button",
            "RECTANGLE",
            true,
            List.of(),
            new FigmaBoundingBox(50, 120, 150, 40),
            new FigmaConstraints("TOP", "LEFT"),
            List.of(buttonFill),
            List.of(),
            null,
            8.0,
            null,
            null,
            null, null, null, null, null,
            16.0, 16.0, 12.0, 12.0, null,
            List.of(new FigmaEffect("DROP_SHADOW", true, 4.0, 
                new FigmaColor(0, 0, 0, 0.25), null, 0.0)),
            1.0,
            null,
            false,
            false
        );
        
        // Create container frame
        var containerNode = new FigmaNode(
            "container-1",
            "Main Container",
            "FRAME",
            true,
            List.of(titleNode, buttonNode),
            new FigmaBoundingBox(0, 0, 400, 300),
            new FigmaConstraints("TOP", "LEFT"),
            List.of(FigmaFill.solid(FigmaColor.WHITE)),
            List.of(),
            null,
            null,
            null,
            null,
            "VERTICAL", "FIXED", "FIXED", "MIN", "MIN",
            24.0, 24.0, 24.0, 24.0, 16.0,
            List.of(),
            1.0,
            null,
            false,
            true
        );
        
        // Create document
        return new FigmaDocument(
            containerNode,
            Map.of(),
            Map.of(),
            "Sample Design System",
            Instant.now(),
            null,
            "1.0"
        );
    }
    
    /**
     * Save document to JSON file
     */
    private void saveToFile(FigmaDocument document, String filename) throws IOException {
        var objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        objectMapper.writerWithDefaultPrettyPrinter()
                   .writeValue(Path.of(filename).toFile(), document);
    }
}
