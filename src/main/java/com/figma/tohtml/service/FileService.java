package com.figma.tohtml.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

/**
 * Service for file operations using Java 17 NIO.2
 */
@Service
public class FileService {
    
    private static final Logger logger = LoggerFactory.getLogger(FileService.class);
    
    /**
     * Save content to file with UTF-8 encoding
     */
    public void saveToFile(String content, Path filePath) throws IOException {
        logger.info("💾 Saving {} characters to: {}", content.length(), filePath);
        
        // Create parent directories if they don't exist
        var parent = filePath.getParent();
        if (parent != null && !Files.exists(parent)) {
            Files.createDirectories(parent);
            logger.debug("📁 Created directories: {}", parent);
        }
        
        // Write file with UTF-8 encoding
        Files.writeString(filePath, content, StandardCharsets.UTF_8, 
                         StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        
        logger.info("✅ File saved successfully: {}", filePath);
    }
    
    /**
     * Read content from file with UTF-8 encoding
     */
    public String readFromFile(Path filePath) throws IOException {
        if (!Files.exists(filePath)) {
            throw new IOException("File not found: " + filePath);
        }
        
        logger.info("📖 Reading file: {}", filePath);
        var content = Files.readString(filePath, StandardCharsets.UTF_8);
        logger.debug("📄 Read {} characters", content.length());
        
        return content;
    }
    
    /**
     * Check if file exists
     */
    public boolean exists(Path filePath) {
        return Files.exists(filePath);
    }
    
    /**
     * Get file size in bytes
     */
    public long getFileSize(Path filePath) throws IOException {
        return Files.size(filePath);
    }
    
    /**
     * Create directory if it doesn't exist
     */
    public void createDirectories(Path directoryPath) throws IOException {
        if (!Files.exists(directoryPath)) {
            Files.createDirectories(directoryPath);
            logger.info("📁 Created directory: {}", directoryPath);
        }
    }
}
