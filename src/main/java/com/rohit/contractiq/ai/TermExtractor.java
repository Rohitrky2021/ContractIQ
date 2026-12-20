package com.rohit.contractiq.ai;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.stereotype.Service;

@Service
public class TermExtractor {

    private static final Logger log = LoggerFactory.getLogger(TermExtractor.class);

    private static final String SYSTEM_PROMPT = """
            You are a contract analysis assistant. Extract structured payment and party terms from the provided contract text.
            Rules:
            - partyA: first named party (typically the client/buyer)
            - partyB: second named party (typically the vendor/service provider)
            - totalAmount: numeric total contract amount without currency symbols or commas
            - currency: 3-letter ISO currency code (e.g. INR, USD, EUR)
            - dueDate: payment due date in ISO-8601 format (YYYY-MM-DD), or null if absent
            - paymentTermsDays: integer number of days for payment terms (e.g. 30 for Net 30)
            - lateFeePercent: numeric percentage for late payment fee (e.g. 2 for 2%)
            - milestones: compact JSON array string of payment milestones, or "[]" if none
            Return only values supported by the contract text. Use null for missing fields.
            """;

    private final ChatClient chatClient;
    private final RegexTermExtractor regexTermExtractor;
    private final Environment environment;

    public TermExtractor(
            ChatClient.Builder chatClientBuilder,
            RegexTermExtractor regexTermExtractor,
            Environment environment
    ) {
        this.chatClient = chatClientBuilder.build();
        this.regexTermExtractor = regexTermExtractor;
        this.environment = environment;
    }

    public ExtractionResult extract(String contractText) {
        if (environment.acceptsProfiles(Profiles.of("offline"))) {
            log.info("Offline profile active; using RegexTermExtractor.");
            return new ExtractionResult(regexTermExtractor.extract(contractText), "REGEX");
        }

        try {
            ExtractedTerms terms = chatClient.prompt()
                    .system(SYSTEM_PROMPT)
                    .user(contractText)
                    .call()
                    .entity(ExtractedTerms.class);

            if (terms == null) {
                log.warn("Gemini returned null terms; falling back to RegexTermExtractor.");
                return new ExtractionResult(regexTermExtractor.extract(contractText), "REGEX_FALLBACK");
            }
            return new ExtractionResult(terms, "GEMINI");
        } catch (Exception ex) {
            log.warn("AI extraction failed ({}); falling back to RegexTermExtractor.", ex.getMessage());
            return new ExtractionResult(regexTermExtractor.extract(contractText), "REGEX_FALLBACK");
        }
    }

    public record ExtractionResult(ExtractedTerms terms, String source) {
    }
}
