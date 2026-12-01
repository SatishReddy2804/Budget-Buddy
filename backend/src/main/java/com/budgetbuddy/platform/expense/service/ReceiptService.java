package com.budgetbuddy.platform.expense.service;

import com.budgetbuddy.platform.common.exception.BadRequestException;
import com.budgetbuddy.platform.common.exception.ResourceNotFoundException;
import com.budgetbuddy.platform.expense.dto.ParsedReceiptDto;
import com.budgetbuddy.platform.expense.model.Receipt;
import com.budgetbuddy.platform.expense.model.ReceiptLineItem;
import com.budgetbuddy.platform.expense.ocr.OcrResult;
import com.budgetbuddy.platform.expense.ocr.OcrService;
import com.budgetbuddy.platform.expense.ocr.ReceiptExtractionEngine;
import com.budgetbuddy.platform.expense.repository.ReceiptLineItemRepository;
import com.budgetbuddy.platform.expense.repository.ReceiptRepository;
import com.budgetbuddy.platform.user.model.User;
import com.budgetbuddy.platform.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ReceiptService {

    private static final Logger log = LoggerFactory.getLogger(ReceiptService.class);
    private static final long MAX_FILE_SIZE_BYTES = 15L * 1024 * 1024;

    private final ReceiptRepository receiptRepository;
    private final ReceiptLineItemRepository lineItemRepository;
    private final UserRepository userRepository;
    private final OcrService ocrService;
    private final ReceiptExtractionEngine extractionEngine;

    @Value("${application.upload.dir:uploads/receipts}")
    private String uploadDir;

    @Transactional
    public ParsedReceiptDto uploadAndProcessReceipt(Long userId, MultipartFile file) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));

        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Please select a receipt image to upload.");
        }

        if (file.getSize() > MAX_FILE_SIZE_BYTES) {
            throw new BadRequestException("File size exceeds 15MB limit.");
        }

        byte[] fileBytes;
        try {
            fileBytes = file.getBytes();
        } catch (IOException ex) {
            throw new BadRequestException("Unable to read uploaded file.");
        }

        String detectedType = detectFileSignature(fileBytes);
        if ("application/pdf".equals(detectedType)) {
            throw new BadRequestException("PDF receipt extraction is not supported yet. Please upload a JPEG, PNG, or WEBP image of your receipt.");
        }
        if (detectedType == null) {
            throw new BadRequestException("Invalid or unsupported file signature. Please upload a genuine JPEG, PNG, or WEBP receipt image.");
        }

        String fileHash = sha256Hex(fileBytes);
        boolean hashDuplicate = !receiptRepository.findByUserAndFileHash(user, fileHash).isEmpty();

        try {
            Path targetDirectory = Paths.get(uploadDir).toAbsolutePath().normalize();
            if (!Files.exists(targetDirectory)) {
                Files.createDirectories(targetDirectory);
            }

            String extension = switch (detectedType) {
                case "image/png" -> ".png";
                case "image/webp" -> ".webp";
                default -> ".jpg";
            };

            String originalName = file.getOriginalFilename() != null
                    ? Paths.get(file.getOriginalFilename()).getFileName().toString()
                    : "receipt" + extension;

            String storedFileName = UUID.randomUUID() + extension;
            Path targetPath = targetDirectory.resolve(storedFileName).normalize();
            if (!targetPath.startsWith(targetDirectory)) {
                throw new BadRequestException("Invalid storage path.");
            }

            Files.write(targetPath, fileBytes);

            OcrResult ocrResult = ocrService.extractText(targetPath.toFile());

            ParsedReceiptDto parsed;
            if (ocrResult.isSuccessful()) {
                parsed = extractionEngine.parseOcrText(ocrResult.getText(), ocrResult.getConfidence());
            } else {
                String errorMsg = ocrResult.getErrorMessage() != null
                        ? ocrResult.getErrorMessage()
                        : "OCR could not extract text from this image. Please enter receipt details manually.";
                parsed = ParsedReceiptDto.builder()
                        .ocrStatus("FAILED")
                        .currency("INR")
                        .confidence(BigDecimal.ZERO)
                        .rawText("")
                        .lineItems(new ArrayList<>())
                        .missingFields(List.of("merchantName", "receiptDate", "totalAmount"))
                        .warnings(new ArrayList<>(List.of(errorMsg)))
                        .build();
            }

            boolean metadataDuplicate = false;
            if (parsed.getMerchantName() != null && parsed.getReceiptDate() != null && parsed.getTotalAmount() != null) {
                metadataDuplicate = !receiptRepository.findByUserAndMerchantNameIgnoreCaseAndReceiptDateAndTotalAmount(
                        user, parsed.getMerchantName(), parsed.getReceiptDate(), parsed.getTotalAmount()).isEmpty();
            }

            boolean isDuplicate = hashDuplicate || metadataDuplicate;
            String dupWarning = null;
            if (hashDuplicate) {
                dupWarning = "This exact receipt file was previously uploaded. Please confirm before saving a duplicate transaction.";
            } else if (metadataDuplicate) {
                dupWarning = "A receipt with matching merchant, date, and total already exists. Please confirm if this is a separate purchase.";
            }

            Receipt receipt = Receipt.builder()
                    .user(user)
                    .originalFileName(originalName)
                    .storedFilePath(targetPath.toString())
                    .mimeType(detectedType)
                    .fileSizeBytes(file.getSize())
                    .fileHash(fileHash)
                    .ocrStatus(ocrResult.isSuccessful() ? "COMPLETED" : "FAILED")
                    .rawOcrText(ocrResult.getText())
                    .ocrConfidence(parsed.getConfidence() != null ? parsed.getConfidence() : BigDecimal.ZERO)
                    .merchantName(parsed.getMerchantName())
                    .receiptDate(parsed.getReceiptDate())
                    .totalAmount(parsed.getTotalAmount())
                    .subtotal(parsed.getSubtotal())
                    .taxAmount(parsed.getTaxAmount())
                    .tipAmount(parsed.getTipAmount())
                    .currency(parsed.getCurrency() != null ? parsed.getCurrency() : "INR")
                    .paymentMethod(parsed.getPaymentMethod())
                    .status("UPLOADED")
                    .build();

            receipt = receiptRepository.save(receipt);

            List<ReceiptLineItem> items = new ArrayList<>();
            if (parsed.getLineItems() != null) {
                for (ParsedReceiptDto.LineItemDto itemDto : parsed.getLineItems()) {
                    items.add(ReceiptLineItem.builder()
                            .receipt(receipt)
                            .itemName(itemDto.getItemName())
                            .quantity(itemDto.getQuantity())
                            .unitPrice(itemDto.getUnitPrice())
                            .totalPrice(itemDto.getTotalPrice())
                            .predictedCategory(parsed.getPredictedCategory())
                            .build());
                }
                lineItemRepository.saveAll(items);
            }

            parsed.setReceiptId(receipt.getId());
            parsed.setPossibleDuplicate(isDuplicate);
            parsed.setDuplicateWarning(dupWarning);
            return parsed;

        } catch (BadRequestException ex) {
            throw ex;
        } catch (IOException ex) {
            log.error("Failed to store receipt file", ex);
            throw new BadRequestException("Failed to store uploaded receipt file securely.");
        }
    }

    @Transactional(readOnly = true)
    public Receipt getReceiptById(Long userId, Long receiptId) {
        Receipt receipt = receiptRepository.findById(receiptId)
                .orElseThrow(() -> new ResourceNotFoundException("Receipt not found: " + receiptId));
        if (!receipt.getUser().getId().equals(userId)) {
            throw new ResourceNotFoundException("Receipt not found");
        }
        return receipt;
    }

    @Transactional(readOnly = true)
    public Resource loadReceiptFile(Long userId, Long receiptId) {
        Receipt receipt = getReceiptById(userId, receiptId);
        try {
            Path baseDir = Paths.get(uploadDir).toAbsolutePath().normalize();
            Path filePath = Paths.get(receipt.getStoredFilePath()).toAbsolutePath().normalize();
            if (!filePath.startsWith(baseDir) || !Files.exists(filePath)) {
                throw new ResourceNotFoundException("Stored receipt file not found");
            }
            return new UrlResource(filePath.toUri());
        } catch (IOException ex) {
            throw new ResourceNotFoundException("Unable to read stored receipt file");
        }
    }

    @Transactional
    public void deleteReceipt(Long userId, Long receiptId) {
        Receipt receipt = getReceiptById(userId, receiptId);
        try {
            Path baseDir = Paths.get(uploadDir).toAbsolutePath().normalize();
            Path filePath = Paths.get(receipt.getStoredFilePath()).toAbsolutePath().normalize();
            if (filePath.startsWith(baseDir)) {
                Files.deleteIfExists(filePath);
            }
        } catch (IOException ex) {
            log.warn("Could not delete stored receipt file {}: {}", receipt.getStoredFilePath(), ex.getMessage());
        }
        receiptRepository.delete(receipt);
    }

    public void deleteAllUserReceiptFiles(User user) {
        List<Receipt> receipts = receiptRepository.findByUserOrderByCreatedAtDesc(user, org.springframework.data.domain.Pageable.unpaged()).getContent();
        Path baseDir = Paths.get(uploadDir).toAbsolutePath().normalize();
        for (Receipt r : receipts) {
            if (r.getStoredFilePath() != null) {
                try {
                    Path p = Paths.get(r.getStoredFilePath()).toAbsolutePath().normalize();
                    if (p.startsWith(baseDir)) {
                        Files.deleteIfExists(p);
                    }
                } catch (IOException ex) {
                    log.warn("Failed to remove receipt file on account deletion: {}", ex.getMessage());
                }
            }
        }
    }

    /**
     * Validate actual file magic bytes rather than trusting client-supplied MIME types.
     */
    protected String detectFileSignature(byte[] bytes) {
        if (bytes == null || bytes.length < 4) {
            return null;
        }
        // JPEG: FF D8 FF
        if ((bytes[0] & 0xFF) == 0xFF && (bytes[1] & 0xFF) == 0xD8 && (bytes[2] & 0xFF) == 0xFF) {
            return "image/jpeg";
        }
        // PNG: 89 50 4E 47
        if ((bytes[0] & 0xFF) == 0x89 && bytes[1] == 0x50 && bytes[2] == 0x4E && bytes[3] == 0x47) {
            return "image/png";
        }
        // WEBP: RIFF....WEBP
        if (bytes.length >= 12
                && bytes[0] == 'R' && bytes[1] == 'I' && bytes[2] == 'F' && bytes[3] == 'F'
                && bytes[8] == 'W' && bytes[9] == 'E' && bytes[10] == 'B' && bytes[11] == 'P') {
            return "image/webp";
        }
        // PDF: %PDF-
        if (bytes.length >= 5 && new String(bytes, 0, 5, StandardCharsets.US_ASCII).equals("%PDF-")) {
            return "application/pdf";
        }
        return null;
    }

    private String sha256Hex(byte[] bytes) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(bytes));
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 algorithm unavailable", ex);
        }
    }
}
