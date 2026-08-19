package com.rikkeipay.runner;

import com.rikkeipay.dto.TransferRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Set;

@Component
public class ValidationTestRunner implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(ValidationTestRunner.class);
    private final Validator validator;

    public ValidationTestRunner(Validator validator) {
        this.validator = validator;
    }

    @Override
    public void run(String... args) throws Exception {
        log.info("=== STARTING RIKKEIPAY DTO VALIDATION SIMULATION ===");

        // Scenario 1: Completely invalid TransferRequest
        TransferRequest invalidRequest = new TransferRequest(
            null,                   // senderAccountId is null
            "",                     // receiverAccountNumber is blank
            "AGRIBANK",              // bankCode is not supported
            new BigDecimal("5000"), // amount is less than 10,000 VND
            "Too long description".repeat(20)
        );

        log.info("Testing Invalid Request:");
        log.info("Request payload: {}", invalidRequest);
        validateAndPrintResults(invalidRequest);

        log.info("--------------------------------------------------");

        // Scenario 2: Valid TransferRequest
        TransferRequest validRequest = new TransferRequest(
            1002025L,
            "0123456789",
            "VCB",
            new BigDecimal("500000.00"),
            "Transfer for lunch bill"
        );

        log.info("Testing Valid Request:");
        log.info("Request payload: {}", validRequest);
        validateAndPrintResults(validRequest);

        log.info("=== END OF SIMULATION ===");
    }

    private void validateAndPrintResults(TransferRequest request) {
        Set<ConstraintViolation<TransferRequest>> violations = validator.validate(request);
        if (!violations.isEmpty()) {
            log.error("VALIDATION FAILED! Found {} violation(s):", violations.size());
            for (ConstraintViolation<TransferRequest> violation : violations) {
                log.error(" - Field [{}]: {} (Invalid Value: [{}])", 
                    violation.getPropertyPath(), 
                    violation.getMessage(), 
                    violation.getInvalidValue());
            }
        } else {
            log.info("VALIDATION SUCCESS! Request is ready for Core Banking execution.");
        }
    }
}