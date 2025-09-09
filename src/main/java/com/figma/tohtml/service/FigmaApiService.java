package com.figma.tohtml.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.figma.tohtml.model.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * Service for loading Figma documents
 */
public class FigmaApiService {
    
    private static final Logger logger = LoggerFactory.getLogger(FigmaApiService.class);
    private static final Pattern FIGMA_URL_PATTERN = 
        Pattern.compile("https://(?:www\\.)?figma\\.com/file/([a-zA-Z0-9]+)");
    
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;
    
    public FigmaApiService() {
        this.httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();
        
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
    }
    
    public FigmaDocument loadFromUrl(String url) throws Exception {
        var fileId = extractFileId(url)
            .orElseThrow(() -> new IllegalArgumentException("Invalid Figma URL: " + url));
        
        String figmaApiToken = System.getenv("FIGMA_API_TOKEN");
        if (figmaApiToken == null || figmaApiToken.isBlank()) {
            logger.warn("⚠️ No Figma API token provided, creating sample document");
            return createSampleDocument(fileId);
        }
        
        logger.info("🌐 Fetching Figma file: {}", fileId);
        
        var request = HttpRequest.newBuilder()
            .uri(URI.create("https://api.figma.com/v1/files/" + fileId))
            .header("X-Figma-Token", figmaApiToken)
            .header("User-Agent", "FigmaToHtml/1.0")
            .timeout(Duration.ofSeconds(30))
            .GET()
            .build();
        
        var response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        
        if (response.statusCode() != 200) {
            throw new IOException("Figma API request failed with status: " + response.statusCode() + 
                                " - " + response.body());
        }
        
        return objectMapper.readValue(response.body(), FigmaDocument.class);
    }
    
    public FigmaDocument loadFromFile(Path filePath) throws Exception {
        if (!Files.exists(filePath)) {
            throw new IOException("File not found: " + filePath);
        }
        
        logger.info("📁 Loading Figma document from: {}", filePath);
        
        var jsonContent = Files.readString(filePath);
        return objectMapper.readValue(jsonContent, FigmaDocument.class);
    }
    
    private Optional<String> extractFileId(String url) {
        var matcher = FIGMA_URL_PATTERN.matcher(url);
        return matcher.find() ? Optional.of(matcher.group(1)) : Optional.empty();
    }
    
    private FigmaDocument createSampleDocument(String fileId) {
        logger.info("🎨 Creating sample Figma document for demonstration");
        
        // Create sample text style
        var titleTextStyle = new FigmaTextStyle(
            "Inter", 700.0, 32.0, "LEFT", "CENTER", 0.0, 38.0, null, null, null,
            List.of(FigmaFill.solid(new FigmaColor(0.1, 0.1, 0.1, 1.0)))
        );
        
        // Create sample text node
        var titleNode = new FigmaNode(
            "title-1", "Main Title", "TEXT", true, List.of(),
            new FigmaBoundingBox(50, 50, 300, 40),
            new FigmaConstraints("TOP", "LEFT"),
            List.of(), List.of(), null, null,
            "Welcome to Figma to HTML Converter!",
            titleTextStyle, null, null, null, null, null,
            null, null, null, null, null,
            List.of(), 1.0, null, false, false
        );
        
        // Create sample button
        var buttonFill = FigmaFill.solid(new FigmaColor(0.2, 0.6, 1.0, 1.0));
        var buttonNode = new FigmaNode(
            "button-1", "Primary Button", "RECTANGLE", true, List.of(),
            new FigmaBoundingBox(50, 120, 150, 40),
            new FigmaConstraints("TOP", "LEFT"),
            List.of(buttonFill), List.of(), null, 8.0, null, null,
            null, null, null, null, null,
            16.0, 16.0, 12.0, 12.0, null,
            List.of(), 1.0, null, false, false
        );
        
        // Create container frame
        var containerNode = new FigmaNode(
            "container-1", "Main Container", "FRAME", true,
            List.of(titleNode, buttonNode),
            new FigmaBoundingBox(0, 0, 400, 300),
            new FigmaConstraints("TOP", "LEFT"),
            List.of(FigmaFill.solid(FigmaColor.WHITE)),
            List.of(), null, null, null, null,
            "VERTICAL", "FIXED", "FIXED", "MIN", "MIN",
            24.0, 24.0, 24.0, 24.0, 16.0,
            List.of(), 1.0, null, false, true
        );
        
        logger.warn("⚠️ Using sample document. Set FIGMA_API_TOKEN environment variable for real API access");
        
        return new FigmaDocument(
            containerNode, Map.of(), Map.of(),
            "Sample Figma Document", Instant.now(), null, "1.0"
        );
    }
}