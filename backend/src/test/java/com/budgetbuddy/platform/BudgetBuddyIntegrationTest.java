package com.budgetbuddy.platform;

import com.budgetbuddy.platform.common.exception.BadRequestException;
import com.budgetbuddy.platform.common.exception.ResourceNotFoundException;
import com.budgetbuddy.platform.expense.dto.CreateTransactionRequest;
import com.budgetbuddy.platform.expense.dto.ParsedReceiptDto;
import com.budgetbuddy.platform.expense.dto.TransactionDto;
import com.budgetbuddy.platform.expense.model.ExpenseCategory;
import com.budgetbuddy.platform.expense.repository.ExpenseCategoryRepository;
import com.budgetbuddy.platform.expense.service.ReceiptService;
import com.budgetbuddy.platform.expense.service.TransactionService;
import com.budgetbuddy.platform.user.dto.AuthResponse;
import com.budgetbuddy.platform.user.dto.RefreshTokenRequest;
import com.budgetbuddy.platform.user.dto.RegisterRequest;
import com.budgetbuddy.platform.user.service.AuthService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class BudgetBuddyIntegrationTest {

    @Autowired private AuthService authService;
    @Autowired private TransactionService transactionService;
    @Autowired private ReceiptService receiptService;
    @Autowired private ExpenseCategoryRepository categoryRepository;

    @Test
    @DisplayName("Should enforce user data isolation across separate accounts")
    void shouldEnforceCrossUserIsolation() {
        AuthResponse userA = authService.register(RegisterRequest.builder()
                .email("usera.iso@budgetbuddy.app")
                .password("Password123!")
                .firstName("User")
                .lastName("A")
                .build());

        AuthResponse userB = authService.register(RegisterRequest.builder()
                .email("userb.iso@budgetbuddy.app")
                .password("Password123!")
                .firstName("User")
                .lastName("B")
                .build());

        ExpenseCategory cat = categoryRepository.findAll().stream().findFirst().orElseThrow();

        TransactionDto created = transactionService.createTransaction(userA.getUserId(), CreateTransactionRequest.builder()
                .categoryId(cat.getId())
                .type("EXPENSE")
                .amount(new BigDecimal("250.00"))
                .transactionDate(LocalDate.now())
                .merchant("Local Store")
                .build());

        // User B must NOT be able to delete or update User A's transaction
        assertThrows(ResourceNotFoundException.class,
                () -> transactionService.deleteTransaction(userB.getUserId(), created.getId()));
    }

    @Test
    @DisplayName("Should rotate refresh token and reject reuse of revoked token")
    void shouldRotateRefreshToken() {
        AuthResponse reg = authService.register(RegisterRequest.builder()
                .email("rotate@budgetbuddy.app")
                .password("Password123!")
                .firstName("Rotate")
                .lastName("Test")
                .build());

        String firstRefresh = reg.getRefreshToken();
        AuthResponse refreshed = authService.refreshToken(RefreshTokenRequest.builder().refreshToken(firstRefresh).build());

        assertNotNull(refreshed.getAccessToken());
        assertNotEquals(firstRefresh, refreshed.getRefreshToken());

        // Reusing old revoked token must fail
        assertThrows(BadRequestException.class,
                () -> authService.refreshToken(RefreshTokenRequest.builder().refreshToken(firstRefresh).build()));
    }

    @Test
    @DisplayName("Should reject PDFs explicitly and never fabricate text on invalid/unreadable PNG upload")
    void shouldRejectPdfAndNotFabricateOcr() {
        AuthResponse user = authService.register(RegisterRequest.builder()
                .email("ocr.test@budgetbuddy.app")
                .password("Password123!")
                .firstName("Ocr")
                .lastName("Tester")
                .build());

        // PDF magic bytes %PDF-
        MockMultipartFile pdfFile = new MockMultipartFile(
                "file", "receipt.pdf", "application/pdf", "%PDF-1.4 sample".getBytes(StandardCharsets.US_ASCII));
        BadRequestException pdfEx = assertThrows(BadRequestException.class,
                () -> receiptService.uploadAndProcessReceipt(user.getUserId(), pdfFile));
        assertTrue(pdfEx.getMessage().contains("PDF"));

        // Invalid signature (plain text disguised as jpg)
        MockMultipartFile fakeImg = new MockMultipartFile(
                "file", "fake.jpg", "image/jpeg", "not an image".getBytes(StandardCharsets.UTF_8));
        assertThrows(BadRequestException.class,
                () -> receiptService.uploadAndProcessReceipt(user.getUserId(), fakeImg));

        // Valid PNG signature with unreadable body -> OCR fails honestly without fabricating text
        byte[] minimalPng = new byte[]{(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A, 0x00, 0x00};
        MockMultipartFile corruptPng = new MockMultipartFile(
                "file", "corrupt.png", "image/png", minimalPng);
        ParsedReceiptDto parsed = receiptService.uploadAndProcessReceipt(user.getUserId(), corruptPng);
        assertEquals("FAILED", parsed.getOcrStatus());
        assertNull(parsed.getMerchantName());
        assertNull(parsed.getTotalAmount());
        assertEquals(BigDecimal.ZERO, parsed.getConfidence());
    }
}
