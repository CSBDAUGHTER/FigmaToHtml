package com.figma.tohtml;

import com.figma.tohtml.service.FigmaConverterService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.util.Scanner;

/**
 * Main Spring Boot application for Figma to HTML conversion
 * Uses Java 17 features for modern, efficient code
 */
@SpringBootApplication
public class FigmaToHtmlApplication {
    
    private static final Logger logger = LoggerFactory.getLogger(FigmaToHtmlApplication.class);
    
    public static void main(String[] args) {
        logger.info("Starting Figma to HTML Converter with Java {}", Runtime.version());
        SpringApplication.run(FigmaToHtmlApplication.class, args);
    }
    
    @Bean
    public CommandLineRunner commandLineRunner(FigmaConverterService converterService) {
        return args -> {
            if (args.length >= 2) {
                // Command line mode
                String input = args[0];
                String output = args[1];
                logger.info("Converting {} to {}", input, output);
                converterService.convert(input, output);
            } else {
                // Interactive mode
                runInteractiveMode(converterService);
            }
        };
    }
    
    private void runInteractiveMode(FigmaConverterService converterService) {
        try (var scanner = new Scanner(System.in)) {
            System.out.println("""
                ╔══════════════════════════════════════╗
                ║     Figma to HTML Converter          ║
                ║        Java 17 Edition              ║
                ╚══════════════════════════════════════╝
                """);
            
            System.out.print("Enter Figma file URL or local path: ");
            String input = scanner.nextLine().trim();
            
            if (input.isEmpty()) {
                System.out.println("No input provided. Exiting...");
                return;
            }
            
            System.out.print("Enter output HTML file path (default: output.html): ");
            String output = scanner.nextLine().trim();
            if (output.isEmpty()) {
                output = "output.html";
            }
            
            System.out.println("\n🚀 Starting conversion...");
            converterService.convert(input, output);
            System.out.println("✅ Conversion completed successfully!");
            
        } catch (Exception e) {
            logger.error("Error during interactive conversion", e);
            System.err.println("❌ Conversion failed: " + e.getMessage());
        }
    }
}
