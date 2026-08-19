package com.rikkeipay;

import com.rikkeipay.dto.TransferRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import java.math.BigDecimal;
import java.util.Set;

@SpringBootApplication
public class Application implements CommandLineRunner {

    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }

    @Override
    public void run(String... args) {
        System.out.println("====================================================================");
        System.out.println("      RIKKEIPAY SYSTEM INITIALIZED - DEMONSTRATING VALIDATION       ");
        System.out.println("====================================================================");

        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        Validator validator = factory.getValidator();

        System.out.println("\n[SCENARIO 1] Validating a completely INVALID transfer request...");
        TransferRequest invalidRequest = new TransferRequest(
            "",                       // Invalid: blank sender
            "abc12345",                // Invalid: contains alphabets
            "XYZ",                     // Invalid: bank code not in allowed list
            new BigDecimal("5000.00"), // Invalid: less than 10,000 VND
            "Test invalid transfer description"
        );

        Set<ConstraintViolation<TransferRequest>> violations = validator.validate(invalidRequest);
        if (!violations.isEmpty()) {
            System.out.println("❌ VALIDATION BLOCKED THE REQUEST WITH THE FOLLOWING ERRORS:");
            violations.forEach(violation -> 
                System.out.printf("  - Field: '%s' | Error: %s (Value entered: %s)%n", 
                    violation.getPropertyPath(), violation.getMessage(), violation.getInvalidValue())
            );
        } else {
            System.out.println("✅ Verification passed!");
        }

        System.out.println("\n[SCENARIO 2] Validating a VALID transfer request...");
        TransferRequest validRequest = new TransferRequest(
            "SND-99281-ACC",
            "1903345892011",
            "TCB",
            new BigDecimal("500000.00"),
            "Payment for monthly workspace subscription"
        );

        Set<ConstraintViolation<TransferRequest>> cleanViolations = validator.validate(validRequest);
        if (cleanViolations.isEmpty()) {
            System.out.println("✅ REQUEST VALIDATED SUCCESSFULLY! Executing transfer routing service...");
            System.out.println("Sending to Core Banking System...");
            System.out.println("Transaction Response: ID=TXN-" + System.currentTimeMillis() + " | Status=SUCCESS | Message=Completed successfully");
        } else {
            System.out.println("❌ Unexpected validation errors occurred.");
        }
        System.out.println("====================================================================");
    }
}