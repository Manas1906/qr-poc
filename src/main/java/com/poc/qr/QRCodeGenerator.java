package com.poc.qr;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageConfig;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.FileSystems;
import java.nio.file.Path;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

/**
 * Utility class for generating static QR codes using ZXing.
 */
public class QRCodeGenerator {

    // -----------------------------------------------------------------------
    // 1. Generate QR code and save to file
    // -----------------------------------------------------------------------

    /**
     * Generates a QR code image and saves it to the specified file path.
     *
     * @param content   the text/URL to encode
     * @param filePath  output file path (e.g., "output/qr.png")
     * @param width     image width in pixels
     * @param height    image height in pixels
     * @throws WriterException if encoding fails
     * @throws IOException     if file write fails
     */
    public static void generateToFile(String content, String filePath,
                                      int width, int height)
            throws WriterException, IOException {

        BitMatrix bitMatrix = encode(content, width, height);
        Path path = FileSystems.getDefault().getPath(filePath);
        MatrixToImageWriter.writeToPath(bitMatrix, "PNG", path);
        System.out.println("QR code saved to: " + path.toAbsolutePath());
    }

    // -----------------------------------------------------------------------
    // 2. Generate QR code and return as byte array (PNG bytes)
    // -----------------------------------------------------------------------

    /**
     * Generates a QR code image and returns raw PNG bytes.
     *
     * @param content the text/URL to encode
     * @param width   image width in pixels
     * @param height  image height in pixels
     * @return PNG image bytes
     */
    public static byte[] generateToBytes(String content, int width, int height)
            throws WriterException, IOException {

        BitMatrix bitMatrix = encode(content, width, height);
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            MatrixToImageWriter.writeToStream(bitMatrix, "PNG", baos);
            return baos.toByteArray();
        }
    }

    // -----------------------------------------------------------------------
    // 3. Generate QR code and return as Base64 string (useful for embedding)
    // -----------------------------------------------------------------------

    /**
     * Generates a QR code image and returns a Base64-encoded string.
     * Useful for embedding in HTML as: <img src="data:image/png;base64,...">
     *
     * @param content the text/URL to encode
     * @param width   image width in pixels
     * @param height  image height in pixels
     * @return Base64-encoded PNG string
     */
    public static String generateToBase64(String content, int width, int height)
            throws WriterException, IOException {

        byte[] imageBytes = generateToBytes(content, width, height);
        return Base64.getEncoder().encodeToString(imageBytes);
    }

    // -----------------------------------------------------------------------
    // 4. Generate QR code with custom foreground/background colors
    // -----------------------------------------------------------------------

    /**
     * Generates a QR code with custom colors and saves to file.
     *
     * @param content         the text/URL to encode
     * @param filePath        output file path
     * @param width           image width in pixels
     * @param height          image height in pixels
     * @param foregroundColor ARGB int for QR dots  (e.g. 0xFF000000 = black)
     * @param backgroundColor ARGB int for background (e.g. 0xFFFFFFFF = white)
     */
    public static void generateWithColors(String content, String filePath,
                                          int width, int height,
                                          int foregroundColor, int backgroundColor)
            throws WriterException, IOException {

        BitMatrix bitMatrix = encode(content, width, height);
        MatrixToImageConfig config = new MatrixToImageConfig(foregroundColor, backgroundColor);
        Path path = FileSystems.getDefault().getPath(filePath);
        MatrixToImageWriter.writeToPath(bitMatrix, "PNG", path, config);
        System.out.println("Custom-color QR code saved to: " + path.toAbsolutePath());
    }

    // -----------------------------------------------------------------------
    // Private helper: encode content → BitMatrix
    // -----------------------------------------------------------------------

    private static BitMatrix encode(String content, int width, int height)
            throws WriterException {

        QRCodeWriter writer = new QRCodeWriter();
        Map<EncodeHintType, Object> hints = new HashMap<>();
        hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.H); // High error correction
        hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");
        hints.put(EncodeHintType.MARGIN, 2); // Quiet zone (modules, not pixels)

        return writer.encode(content, BarcodeFormat.QR_CODE, width, height, hints);
    }
}
