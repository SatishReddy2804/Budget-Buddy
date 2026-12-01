package com.budgetbuddy.platform.expense.controller;

import com.budgetbuddy.platform.common.dto.ApiResponse;
import com.budgetbuddy.platform.expense.dto.ParsedReceiptDto;
import com.budgetbuddy.platform.expense.model.Receipt;
import com.budgetbuddy.platform.expense.service.ReceiptService;
import com.budgetbuddy.platform.security.UserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/receipts")
@RequiredArgsConstructor
@Tag(name = "Receipt Scanner", description = "Smart OCR receipt scanning, document intelligence, and line item extraction")
public class ReceiptController {

    private final ReceiptService receiptService;

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload receipt image (JPEG/PNG/WEBP) for OCR extraction and structured parsing")
    public ResponseEntity<ApiResponse<ParsedReceiptDto>> uploadReceipt(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @RequestParam("file") MultipartFile file) {
        ParsedReceiptDto result = receiptService.uploadAndProcessReceipt(userPrincipal.getId(), file);
        String msg = "FAILED".equalsIgnoreCase(result.getOcrStatus())
                ? "Receipt saved, but OCR could not extract text. Please enter details manually."
                : "Receipt scanned and parsed successfully";
        return ResponseEntity.ok(ApiResponse.success(msg, result));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get receipt metadata and raw OCR text by ID")
    public ResponseEntity<ApiResponse<Receipt>> getReceipt(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @PathVariable Long id) {
        Receipt receipt = receiptService.getReceiptById(userPrincipal.getId(), id);
        return ResponseEntity.ok(ApiResponse.success(receipt));
    }

    @GetMapping("/{id}/file")
    @Operation(summary = "Securely download or preview stored receipt image")
    public ResponseEntity<Resource> downloadReceiptFile(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @PathVariable Long id) {
        Receipt receipt = receiptService.getReceiptById(userPrincipal.getId(), id);
        Resource resource = receiptService.loadReceiptFile(userPrincipal.getId(), id);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(receipt.getMimeType()))
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + receipt.getOriginalFileName() + "\"")
                .body(resource);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a receipt and its stored image")
    public ResponseEntity<ApiResponse<Void>> deleteReceipt(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @PathVariable Long id) {
        receiptService.deleteReceipt(userPrincipal.getId(), id);
        return ResponseEntity.ok(ApiResponse.success("Receipt deleted successfully", null));
    }
}
