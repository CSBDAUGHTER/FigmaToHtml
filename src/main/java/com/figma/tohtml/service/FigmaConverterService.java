package com.figma.tohtml.service;

import com.figma.tohtml.model.FigmaDocument;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;

/**
 * Main service for converting Figma files to HTML
 * Orchestrates the conversion process using Java 17 features
 */
@Service
public class FigmaConverterService {
    
    private static final Logger logger = LoggerFactory.getLogger(FigmaConverterService.class);
    
    private final FigmaApiService figmaApiService;
    private final StyleExtractorService styleExtractorService;
    private final HtmlGeneratorService htmlGeneratorService;
    private final FileService fileService;
    
    public FigmaConverterService(
            FigmaApiService figmaApiService,
            StyleExtractorService styleExtractorService,
            HtmlGeneratorService htmlGeneratorService,
            FileService fileService) {
        this.figmaApiService = figmaApiService;
        this.styleExtractorService = styleExtractorService;
        this.htmlGeneratorService = htmlGeneratorService;
        this.fileService = fileService;
    }
    
    /**
     * Convert Figma file to HTML with comprehensive error handling
     */
    public ConversionResult convert(String input, String outputPath) {
        var startTime = Instant.now();
        logger.info("🚀 Starting Figma to HTML conversion");
        logger.info("📁 Input: {}", input);
        logger.info("📄 Output: {}", outputPath);
        
        try {
            // Step 1: Load Figma document
            logger.info("📋 Step 1: Loading Figma document...");
            var document = loadFigmaDocument(input);
            logger.info("✅ Loaded document: {}", document.name());
            
            // Step 2: Extract and generate CSS
            logger.info("🎨 Step 2: Extracting styles and generating CSS...");
            var css = styleExtractorService.extractStyles(document);
            logger.info("✅ Generated {} characters of CSS", css.length());
            
            // Step 3: Generate HTML
            logger.info("🔧 Step 3: Generating HTML structure...");
            var html = htmlGeneratorService.generateHtml(document, css);
            logger.info("✅ Generated {} characters of HTML", html.length());
            
            // Step 4: Save to file
            logger.info("💾 Step 4: Saving to file...");
            fileService.saveToFile(html, Path.of(outputPath));
            
            var duration = Duration.between(startTime, Instant.now());
            logger.info("🎉 Conversion completed successfully in {}ms", duration.toMillis());
            
            return new ConversionResult(
                true,
                "Conversion completed successfully",
                duration,
                html.length(),
                css.length()
            );
            
        } catch (Exception e) {
            var duration = Duration.between(startTime, Instant.now());
            logger.error("❌ Conversion failed after {}ms: {}", duration.toMillis(), e.getMessage(), e);
            
            return new ConversionResult(
                false,
                "Conversion failed: " + e.getMessage(),
                duration,
                0,
                0
            );
        }
    }
    
    /**
     * Load Figma document from URL or file path
     */
    private FigmaDocument loadFigmaDocument(String input) throws Exception {
        if (input.startsWith("http")) {
            logger.debug("🌐 Loading from Figma URL");
            return figmaApiService.loadFromUrl(input);
        } else {
            logger.debug("📁 Loading from local file");
            return figmaApiService.loadFromFile(Path.of(input));
        }
    }
    
    /**
     * Result of a conversion operation
     */
    public record ConversionResult(
        boolean success,
        String message,
        Duration duration,
        int htmlSize,
        int cssSize
    ) {
        
        public void printSummary() {
            if (success) {
                System.out.println("""
                    ✅ Conversion Summary:
                    ⏱️  Duration: %dms
                    📄 HTML Size: %,d characters
                    🎨 CSS Size: %,d characters
                    """.formatted(duration.toMillis(), htmlSize, cssSize));
            } else {
                System.out.println("""
                    ❌ Conversion Failed:
                    ⏱️  Duration: %dms
                    💬 Message: %s
                    """.formatted(duration.toMillis(), message));
            }
        }
    }
}
