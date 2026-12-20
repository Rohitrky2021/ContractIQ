package com.rohit.contractiq.ai;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class RegexTermExtractor {

    private static final Pattern PARTIES_PATTERN = Pattern.compile(
            "(?is)between\\s+([^,\\n]+?)\\s*(?:\\([^)]*\\))?\\s+and\\s+([^,\\n]+?)\\s*(?:\\([^)]*\\)|[.,\\n])"
    );

    private static final Pattern AMOUNT_PATTERN = Pattern.compile(
            "(?i)\\b(INR|USD|EUR|GBP|Rs\\.?|₹|\\$|€|£)\\s*([0-9][0-9,]*(?:\\.[0-9]{1,2})?)"
    );

    private static final Pattern NET_TERMS_PATTERN = Pattern.compile(
            "(?i)\\bNet\\s*[- ]?(\\d{1,3})\\b"
    );

    private static final Pattern LATE_FEE_PATTERN = Pattern.compile(
            "(?i)late\\s+fee(?:\\s+of)?\\s*[:\\-]?\\s*([0-9]+(?:\\.[0-9]+)?)\\s*%"
    );

    private static final Pattern DUE_DATE_ISO_PATTERN = Pattern.compile(
            "(?i)due\\s+(?:date|on|by)[:\\s]+(\\d{4}-\\d{2}-\\d{2})"
    );

    private static final Pattern DUE_DATE_TEXT_PATTERN = Pattern.compile(
            "(?i)due\\s+(?:date|on|by)[:\\s]+([A-Za-z]+\\s+\\d{1,2},\\s+\\d{4})"
    );

    private static final List<DateTimeFormatter> TEXT_DATE_FORMATS = List.of(
            DateTimeFormatter.ofPattern("MMMM d, yyyy", Locale.ENGLISH),
            DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.ENGLISH)
    );

    public ExtractedTerms extract(String text) {
        if (text == null || text.isBlank()) {
            return new ExtractedTerms(null, null, null, null, null, null, null, "[]");
        }

        String partyA = null;
        String partyB = null;
        Matcher partiesMatcher = PARTIES_PATTERN.matcher(text);
        if (partiesMatcher.find()) {
            partyA = partiesMatcher.group(1).trim();
            partyB = partiesMatcher.group(2).trim();
        }

        String currency = null;
        BigDecimal totalAmount = null;
        Matcher amountMatcher = AMOUNT_PATTERN.matcher(text);
        if (amountMatcher.find()) {
            currency = normalizeCurrency(amountMatcher.group(1));
            String rawNum = amountMatcher.group(2).replace(",", "");
            totalAmount = new BigDecimal(rawNum);
        }

        Integer paymentTermsDays = null;
        Matcher netMatcher = NET_TERMS_PATTERN.matcher(text);
        if (netMatcher.find()) {
            paymentTermsDays = Integer.parseInt(netMatcher.group(1));
        }

        BigDecimal lateFeePercent = null;
        Matcher lateFeeMatcher = LATE_FEE_PATTERN.matcher(text);
        if (lateFeeMatcher.find()) {
            lateFeePercent = new BigDecimal(lateFeeMatcher.group(1));
        }

        LocalDate dueDate = extractDueDate(text);

        return new ExtractedTerms(
                partyA,
                partyB,
                totalAmount,
                currency,
                dueDate,
                paymentTermsDays,
                lateFeePercent,
                "[]"
        );
    }

    private LocalDate extractDueDate(String text) {
        Matcher isoMatcher = DUE_DATE_ISO_PATTERN.matcher(text);
        if (isoMatcher.find()) {
            try {
                return LocalDate.parse(isoMatcher.group(1));
            } catch (DateTimeParseException ignored) {
                // Fall through to text date formats
            }
        }

        Matcher textMatcher = DUE_DATE_TEXT_PATTERN.matcher(text);
        if (textMatcher.find()) {
            String candidate = textMatcher.group(1).trim();
            for (DateTimeFormatter formatter : TEXT_DATE_FORMATS) {
                try {
                    return LocalDate.parse(candidate, formatter);
                } catch (DateTimeParseException ignored) {
                    // Try next format
                }
            }
        }
        return null;
    }

    private String normalizeCurrency(String token) {
        String upper = token.trim().toUpperCase(Locale.ROOT);
        if (upper.startsWith("RS") || upper.equals("₹")) {
            return "INR";
        }
        if (upper.equals("$")) {
            return "USD";
        }
        if (upper.equals("€")) {
            return "EUR";
        }
        if (upper.equals("£")) {
            return "GBP";
        }
        return upper;
    }
}
