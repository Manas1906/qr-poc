package com.poc.qr;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

/**
 * Demo entry point showcasing four QR code generation scenarios.
 *
 * Run:
 *   mvn compile exec:java -Dexec.mainClass="com.poc.qrQRCodeGeneratorDemo"
 * Or build the jar and:
 *   java -jar target/qr-code-generator-1.0-SNAPSHOT.jar
 */
public class QRCodeGeneratorDemo {

    public static void main(String[] args) {
        // Create output directory
        try {
            Files.createDirectories(Paths.get("output"));
        } catch (IOException e) {
            System.err.println("Could not create output directory: " + e.getMessage());
            return;
        }

        // ----------------------------------------------------------------
        // Example 1: Simple URL → PNG file
        // ----------------------------------------------------------------
        System.out.println("=== Example 1: URL to PNG file ===");
        try {
            QRCodeGenerator.generateToFile(
                    "https://www.example.com",
                    "output/url_qr.png",
                    300, 300
            );
        } catch (Exception e) {
            System.err.println("Example 1 failed: " + e.getMessage());
        }

        // ----------------------------------------------------------------
        // Example 2: Plain text → PNG file
        // ----------------------------------------------------------------
        System.out.println("\n=== Example 2: Plain text to PNG file ===");
        try {
            QRCodeGenerator.generateToFile(
                    "Hello, ZXing QR Code POC!",
                    "output/text_qr.png",
                    300, 300
            );
        } catch (Exception e) {
            System.err.println("Example 2 failed: " + e.getMessage());
        }

        // ----------------------------------------------------------------
        // Example 3: Generate as byte array (e.g., for HTTP response body)
        // ----------------------------------------------------------------
        System.out.println("\n=== Example 3: Generate as byte array ===");
        try {
            byte[] pngBytes = QRCodeGenerator.generateToBytes(
                    "Byte array QR content",
                    250, 250
            );
            System.out.println("Generated " + pngBytes.length + " bytes (PNG)");
            // In a Spring Boot controller you would return ResponseEntity<byte[]>
        } catch (Exception e) {
            System.err.println("Example 3 failed: " + e.getMessage());
        }

        // ----------------------------------------------------------------
        // Example 4: Generate as Base64 (embed directly in HTML/JSON)
        // ----------------------------------------------------------------
        System.out.println("\n=== Example 4: Generate as Base64 string ===");
        try {
            String base64 = QRCodeGenerator.generateToBase64(
                    "https://api.example.com/product/12345",
                    200, 200
            );
            System.out.println("Base64 length: " + base64.length() + " chars");
            System.out.println("Embed as: <img src=\"data:image/png;base64," + base64.substring(0, 40) + "...\">");
        } catch (Exception e) {
            System.err.println("Example 4 failed: " + e.getMessage());
        }

        // ----------------------------------------------------------------
        // Example 5: Custom colors — dark blue on light yellow
        // ----------------------------------------------------------------
        System.out.println("\n=== Example 5: Custom color QR code ===");
        try {
            int darkBlue  = 0xFF1A237E; // ARGB
            int lightYellow = 0xFFFFF9C4;
            QRCodeGenerator.generateWithColors(
                    "Custom colored QR!",
                    "output/colored_qr.png",
                    300, 300,
                    darkBlue, lightYellow
            );
        } catch (Exception e) {
            System.err.println("Example 5 failed: " + e.getMessage());
        }

        // ----------------------------------------------------------------
        // Example 6: vCard contact data
        // ----------------------------------------------------------------
        System.out.println("\n=== Example 6: vCard contact ===");
        try {
            String vCard = "BEGIN:VCARD\n"
                    + "VERSION:3.0\n"
                    + "FN:John Doe\n"
                    + "ORG:ACME Corp\n"
                    + "TEL:+1-555-123-4567\n"
                    + "EMAIL:john.doe@example.com\n"
                    + "URL:https://johndoe.example.com\n"
                    + "END:VCARD";

            QRCodeGenerator.generateToFile(vCard, "output/vcard_qr.png", 350, 350);
        } catch (Exception e) {
            System.err.println("Example 6 failed: " + e.getMessage());
        }

        System.out.println("\nDone! Check the 'output/' directory for generated QR codes.");
    }
}

