package com.budgetbuddy.platform.expense.ocr;

import com.budgetbuddy.platform.expense.dto.ParsedReceiptDto;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class ReceiptExtractionEngine {

    private static final Pattern DATE_PATTERN_1 = Pattern.compile("\\b(\\d{4})[-/.](\\d{1,2})[-/.](\\d{1,2})\\b");
    private static final Pattern DATE_PATTERN_2 = Pattern.compile("\\b(\\d{1,2})[-/.](\\d{1,2})[-/.](\\d{2,4})\\b");
    private static final Pattern TOTAL_PATTERN = Pattern.compile("(?i)(?:\\bgrand\\s*total\\b|(?<!sub)\\btotal\\b|\\bamount\\s*due\\b|\\bnet\\s*amount\\b)[:\\s]*[₹$€£]?\\s*([0-9]+(?:\\.[0-9]{1,2})?)");
    private static final Pattern SUBTOTAL_PATTERN = Pattern.compile("(?i)(?:\\bsubtotal\\b|\\bsub\\s*total\\b)[:\\s]*[₹$€£]?\\s*([0-9]+(?:\\.[0-9]{1,2})?)");
    private static final Pattern TAX_PATTERN = Pattern.compile("(?i)(?:\\btax\\b|\\bgst\\b|\\bvat\\b|\\bcgst\\b|\\bsgst\\b)(?:\\s*\\([^)]*\\))?[:\\s]*[₹$€£]?\\s*([0-9]+(?:\\.[0-9]{1,2})?)");
    private static final Pattern TIP_PATTERN = Pattern.compile("(?i)(?:\\btip\\b|\\bgratuity\\b)[:\\s]*[₹$€£]?\\s*([0-9]+(?:\\.[0-9]{1,2})?)");
    private static final Pattern PAYMENT_PATTERN = Pattern.compile("(?i)(?:\\bpayment(?:\\s*method)?|\\bpaid\\s*(?:by|via))[: \\t]*([A-Za-z0-9 \\t/-]{2,25})");
    private static final Pattern QTY_LINE_ITEM_PATTERN = Pattern.compile("^(\\d+(?:\\.\\d+)?)\\s*[xX*]\\s*(.+?)\\s+([0-9]+(?:\\.[0-9]{1,2})?)$");
    private static final Pattern LINE_ITEM_PATTERN = Pattern.compile("^(.+?)\\s+([0-9]+(?:\\.[0-9]{1,2})?)$");

    public ParsedReceiptDto parseOcrText(String rawText, BigDecimal ocrConfidence) {
        if (rawText == null || rawText.isBlank()) {
            return ParsedReceiptDto.builder()
                    .ocrStatus("FAILED")
                    .rawText("")
                    .confidence(BigDecimal.ZERO)
                    .currency("INR")
                    .lineItems(List.of())
                    .missingFields(List.of("merchantName", "receiptDate", "totalAmount"))
                    .warnings(List.of("OCR extracted empty text. Please enter receipt details manually."))
                    .build();
        }

        List<String> warnings = new ArrayList<>();
        List<String> missingFields = new ArrayList<>();

        String merchant = extractMerchant(rawText);
        LocalDate receiptDate = extractDate(rawText);
        BigDecimal total = extractRegexAmount(TOTAL_PATTERN, rawText);
        BigDecimal subtotal = extractRegexAmount(SUBTOTAL_PATTERN, rawText);
        BigDecimal tax = extractRegexAmount(TAX_PATTERN, rawText);
        BigDecimal tip = extractRegexAmount(TIP_PATTERN, rawText);
        String currency = detectCurrency(rawText);
        String paymentMethod = extractPaymentMethod(rawText);
        List<ParsedReceiptDto.LineItemDto> lineItems = extractLineItems(rawText);

        if (total == null) {
            if (subtotal != null) {
                total = tax != null ? subtotal.add(tax) : subtotal;
                if (tip != null) {
                    total = total.add(tip);
                }
            } else if (!lineItems.isEmpty()) {
                total = lineItems.stream()
                        .map(ParsedReceiptDto.LineItemDto::getTotalPrice)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
            }
        }

        if (merchant == null || merchant.isBlank()) {
            missingFields.add("merchantName");
            warnings.add("Merchant name could not be extracted. Please enter manually.");
        }
        if (receiptDate == null) {
            missingFields.add("receiptDate");
            warnings.add("Receipt date could not be detected. Please verify and select the actual date.");
        }
        if (total == null) {
            missingFields.add("totalAmount");
            warnings.add("Total amount could not be reliably extracted. Please enter manually.");
        }

        String predictedCategory = predictCategory(rawText, merchant != null ? merchant : "");
        BigDecimal computedConfidence = computeExtractionConfidence(ocrConfidence, merchant, receiptDate, total, lineItems.size());

        return ParsedReceiptDto.builder()
                .ocrStatus("COMPLETED")
                .merchantName(merchant)
                .receiptDate(receiptDate)
                .totalAmount(total != null ? total.setScale(2, RoundingMode.HALF_UP) : null)
                .subtotal(subtotal != null ? subtotal.setScale(2, RoundingMode.HALF_UP) : null)
                .taxAmount(tax != null ? tax.setScale(2, RoundingMode.HALF_UP) : null)
                .tipAmount(tip != null ? tip.setScale(2, RoundingMode.HALF_UP) : null)
                .currency(currency)
                .paymentMethod(paymentMethod)
                .predictedCategory(predictedCategory)
                .confidence(computedConfidence)
                .rawText(rawText)
                .lineItems(lineItems)
                .missingFields(missingFields)
                .warnings(warnings)
                .build();
    }

    private BigDecimal computeExtractionConfidence(BigDecimal ocrConfidence, String merchant, LocalDate date, BigDecimal total, int itemCount) {
        double baseOcr = (ocrConfidence != null && ocrConfidence.compareTo(BigDecimal.ZERO) > 0)
                ? ocrConfidence.doubleValue()
                : 0.0;
        if (baseOcr <= 0.0) {
            return BigDecimal.ZERO;
        }
        int found = 0;
        if (merchant != null && !merchant.isBlank()) found++;
        if (date != null) found++;
        if (total != null && total.compareTo(BigDecimal.ZERO) > 0) found++;
        if (itemCount > 0) found++;

        double completenessFactor = 0.4 + (0.6 * (found / 4.0));
        double finalScore = Math.min(99.0, baseOcr * completenessFactor);
        return BigDecimal.valueOf(finalScore).setScale(2, RoundingMode.HALF_UP);
    }

    private String extractMerchant(String text) {
        String[] lines = text.split("\\r?\\n");
        for (String line : lines) {
            String trimmed = line.trim();
            String lower = trimmed.toLowerCase();
            if (lower.startsWith("date") || lower.startsWith("total") || lower.startsWith("subtotal")
                    || lower.startsWith("tax") || lower.startsWith("gst") || lower.startsWith("payment")) {
                continue;
            }
            String clean = trimmed.replaceAll("[^a-zA-Z0-9\\s&'.-]", "").trim();
            if (clean.length() >= 3
                    && !clean.matches("^[0-9.\\s/-]+$")
                    && !clean.equalsIgnoreCase("TAX INVOICE")
                    && !clean.equalsIgnoreCase("CASH RECEIPT")
                    && !clean.equalsIgnoreCase("RECEIPT")
                    && !clean.equalsIgnoreCase("BILL")) {
                return clean;
            }
        }
        return null;
    }

    private LocalDate extractDate(String text) {
        Matcher m1 = DATE_PATTERN_1.matcher(text);
        if (m1.find()) {
            try {
                int y = Integer.parseInt(m1.group(1));
                int m = Integer.parseInt(m1.group(2));
                int d = Integer.parseInt(m1.group(3));
                return LocalDate.of(y, m, d);
            } catch (Exception ignored) {}
        }

        Matcher m2 = DATE_PATTERN_2.matcher(text);
        if (m2.find()) {
            try {
                int d = Integer.parseInt(m2.group(1));
                int m = Integer.parseInt(m2.group(2));
                int y = Integer.parseInt(m2.group(3));
                if (y < 100) y += 2000;
                return LocalDate.of(y, m, d);
            } catch (Exception ignored) {}
        }
        return null;
    }

    private BigDecimal extractRegexAmount(Pattern pattern, String text) {
        Matcher m = pattern.matcher(text);
        if (m.find()) {
            try {
                return new BigDecimal(m.group(1));
            } catch (Exception ignored) {}
        }
        return null;
    }

    private String detectCurrency(String text) {
        if (text.contains("$") || text.toUpperCase().contains("USD")) return "USD";
        if (text.contains("€") || text.toUpperCase().contains("EUR")) return "EUR";
        if (text.contains("£") || text.toUpperCase().contains("GBP")) return "GBP";
        return "INR";
    }

    private String extractPaymentMethod(String text) {
        Matcher m = PAYMENT_PATTERN.matcher(text);
        if (m.find()) {
            return m.group(1).trim();
        }
        String lower = text.toLowerCase();
        if (lower.contains("upi") || lower.contains("gpay") || lower.contains("phonepe") || lower.contains("paytm")) return "UPI";
        if (lower.contains("visa") || lower.contains("mastercard") || lower.contains("credit card") || lower.contains("debit card")) return "Card";
        if (lower.contains("cash")) return "Cash";
        return null;
    }

    private List<ParsedReceiptDto.LineItemDto> extractLineItems(String text) {
        List<ParsedReceiptDto.LineItemDto> items = new ArrayList<>();
        String[] lines = text.split("\\r?\\n");
        for (String line : lines) {
            String trimmed = line.trim();
            String lower = trimmed.toLowerCase();
            if (trimmed.length() <= 4 || lower.contains("total") || lower.contains("subtotal")
                    || lower.contains("tax") || lower.contains("gst") || lower.contains("tip")
                    || lower.contains("date") || lower.contains("payment")) {
                continue;
            }

            Matcher qm = QTY_LINE_ITEM_PATTERN.matcher(trimmed);
            if (qm.find()) {
                try {
                    BigDecimal qty = new BigDecimal(qm.group(1));
                    String name = qm.group(2).trim();
                    BigDecimal totalPrice = new BigDecimal(qm.group(3));
                    if (totalPrice.compareTo(BigDecimal.ZERO) > 0 && qty.compareTo(BigDecimal.ZERO) > 0 && name.length() > 1) {
                        BigDecimal unitPrice = totalPrice.divide(qty, 2, RoundingMode.HALF_UP);
                        items.add(ParsedReceiptDto.LineItemDto.builder()
                                .itemName(name)
                                .quantity(qty)
                                .unitPrice(unitPrice)
                                .totalPrice(totalPrice)
                                .build());
                        continue;
                    }
                } catch (Exception ignored) {}
            }

            Matcher m = LINE_ITEM_PATTERN.matcher(trimmed);
            if (m.find()) {
                String name = m.group(1).trim();
                try {
                    BigDecimal price = new BigDecimal(m.group(2));
                    if (price.compareTo(BigDecimal.ZERO) > 0 && name.length() > 2) {
                        items.add(ParsedReceiptDto.LineItemDto.builder()
                                .itemName(name)
                                .quantity(BigDecimal.ONE)
                                .unitPrice(price)
                                .totalPrice(price)
                                .build());
                    }
                } catch (Exception ignored) {}
            }
        }
        return items;
    }

    private String predictCategory(String text, String merchant) {
        String combined = (merchant + " " + text).toLowerCase();
        if (combined.contains("grocery") || combined.contains("mart") || combined.contains("supermarket") || combined.contains("milk") || combined.contains("vegetable")) {
            return "Groceries";
        }
        if (combined.contains("restaurant") || combined.contains("cafe") || combined.contains("coffee") || combined.contains("kitchen") || combined.contains("dining") || combined.contains("food")) {
            return "Food & Dining";
        }
        if (combined.contains("petrol") || combined.contains("fuel") || combined.contains("uber") || combined.contains("ola") || combined.contains("metro") || combined.contains("transport")) {
            return "Transport & Fuel";
        }
        if (combined.contains("pharmacy") || combined.contains("hospital") || combined.contains("medical") || combined.contains("clinic") || combined.contains("health")) {
            return "Healthcare & Medical";
        }
        if (combined.contains("power") || combined.contains("electricity") || combined.contains("water") || combined.contains("internet") || combined.contains("broadband")) {
            return "Utilities & Bills";
        }
        return "Shopping & Personal";
    }
}
