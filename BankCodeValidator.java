package com.rikkeipay.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.util.Set;

public class BankCodeValidator implements ConstraintValidator<ValidBankCode, String> {
    private static final Set<String> ALLOWED_BANKS = Set.of("VCB", "TCB", "MB", "ACB", "BIDV");

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null) {
            return false;
        }
        return ALLOWED_BANKS.contains(value.toUpperCase());
    }
}