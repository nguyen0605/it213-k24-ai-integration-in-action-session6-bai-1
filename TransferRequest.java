package com.rikkeipay.dto;

import com.rikkeipay.validation.ValidBankCode;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record TransferRequest(
    @NotBlank(message = "Sender account ID must not be blank")
    String senderAccountId,

    @NotBlank(message = "Receiver account number must not be blank")
    @Pattern(regexp = "^[0-9]{6,20}$", message = "Receiver account number must contain between 6 and 20 digits")
    String receiverAccountNumber,

    @NotBlank(message = "Bank code must not be blank")
    @ValidBankCode
    String bankCode,

    @NotNull(message = "Transfer amount must not be null")
    @DecimalMin(value = "10000.00", message = "Transfer amount must be at least 10,000 VND")
    BigDecimal amount,

    @Size(max = 255, message = "Description length must not exceed 255 characters")
    String description
) {}