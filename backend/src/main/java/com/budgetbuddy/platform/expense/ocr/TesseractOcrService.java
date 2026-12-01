package com.budgetbuddy.platform.expense.ocr;

import net.sourceforge.tess4j.ITesseract;
import net.sourceforge.tess4j.Tesseract;
import net.sourceforge.tess4j.TesseractException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Service
public class TesseractOcrService implements OcrService {

    private static final Logger log = LoggerFactory.getLogger(TesseractOcrService.class);

    @Override
    public OcrResult extractText(File imageFile) {
        if (imageFile == null || !imageFile.exists()) {
            return OcrResult.builder()
                    .successful(false)
                    .text("")
                    .errorMessage("Image file does not exist")
                    .confidence(BigDecimal.ZERO)
                    .build();
        }

        BufferedImage sourceImage;
        try {
            sourceImage = ImageIO.read(imageFile);
            if (sourceImage == null) {
                return OcrResult.builder()
                        .successful(false)
                        .text("")
                        .errorMessage("Unreadable or corrupted image file. Please upload a valid JPEG, PNG, or WEBP receipt image.")
                        .confidence(BigDecimal.ZERO)
                        .build();
            }
        } catch (IOException ex) {
            log.warn("Failed to decode image file for OCR: {}", ex.getMessage());
            return OcrResult.builder()
                    .successful(false)
                    .text("")
                    .errorMessage("Unable to decode image file. Please upload a valid receipt image or enter details manually.")
                    .confidence(BigDecimal.ZERO)
                    .build();
        }

        BufferedImage preprocessed = preprocessImage(sourceImage);

        try {
            ITesseract tesseract = new Tesseract();
            String tessDataPrefix = resolveTessDataPath();
            if (tessDataPrefix != null) {
                tesseract.setDatapath(tessDataPrefix);
            }
            tesseract.setLanguage("eng");

            String result = tesseract.doOCR(preprocessed);
            if (result == null || result.isBlank()) {
                return OcrResult.builder()
                        .successful(false)
                        .text("")
                        .confidence(BigDecimal.ZERO)
                        .errorMessage("OCR could not detect readable text in this image. Please enter receipt details manually.")
                        .build();
            }

            BigDecimal estimatedConfidence = estimateOcrTextQuality(result);
            return OcrResult.builder()
                    .text(result.trim())
                    .confidence(estimatedConfidence)
                    .successful(true)
                    .build();
        } catch (UnsatisfiedLinkError | NoClassDefFoundError ex) {
            log.warn("Native Tesseract library is not installed on this host: {}", ex.getMessage());
            return OcrResult.builder()
                    .successful(false)
                    .text("")
                    .confidence(BigDecimal.ZERO)
                    .errorMessage("OCR engine (Tesseract) is not available on this server. Your receipt was saved—please enter the transaction details manually.")
                    .build();
        } catch (TesseractException ex) {
            log.warn("Tesseract OCR processing failed: {}", ex.getMessage());
            return OcrResult.builder()
                    .successful(false)
                    .text("")
                    .confidence(BigDecimal.ZERO)
                    .errorMessage("OCR processing failed to read the receipt. Please enter the transaction details manually.")
                    .build();
        } catch (Exception ex) {
            log.error("Unexpected OCR error", ex);
            return OcrResult.builder()
                    .successful(false)
                    .text("")
                    .confidence(BigDecimal.ZERO)
                    .errorMessage("Unexpected OCR failure. Your receipt was saved—please enter details manually.")
                    .build();
        }
    }

    /**
     * Resize small images for better OCR legibility and convert to grayscale.
     */
    protected BufferedImage preprocessImage(BufferedImage original) {
        int width = original.getWidth();
        int height = original.getHeight();
        double scale = 1.0;

        if (width < 1000 && width > 0) {
            scale = Math.min(2.0, 1000.0 / width);
        } else if (width > 2400) {
            scale = 2400.0 / width;
        }

        int targetW = Math.max(1, (int) Math.round(width * scale));
        int targetH = Math.max(1, (int) Math.round(height * scale));

        BufferedImage grayscale = new BufferedImage(targetW, targetH, BufferedImage.TYPE_BYTE_GRAY);
        Graphics2D g2d = grayscale.createGraphics();
        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g2d.drawImage(original, 0, 0, targetW, targetH, null);
        g2d.dispose();
        return grayscale;
    }

    private String resolveTessDataPath() {
        String envPath = System.getenv("TESSDATA_PREFIX");
        if (envPath != null && !envPath.isBlank() && Files.exists(Paths.get(envPath))) {
            return envPath;
        }
        String[] commonPaths = {
                "/usr/share/tesseract-ocr/5/tessdata",
                "/usr/share/tesseract-ocr/4.00/tessdata",
                "/usr/share/tessdata",
                "C:\\Program Files\\Tesseract-OCR\\tessdata"
        };
        for (String candidate : commonPaths) {
            Path p = Paths.get(candidate);
            if (Files.exists(p)) {
                return candidate;
            }
        }
        return null;
    }

    private BigDecimal estimateOcrTextQuality(String text) {
        int totalChars = text.length();
        if (totalChars == 0) {
            return BigDecimal.ZERO;
        }
        long alnumCount = text.chars().filter(c -> Character.isLetterOrDigit(c) || Character.isWhitespace(c)).count();
        double ratio = (double) alnumCount / totalChars;
        double score = Math.max(20.0, Math.min(95.0, ratio * 95.0));
        return BigDecimal.valueOf(score).setScale(2, RoundingMode.HALF_UP);
    }
}
