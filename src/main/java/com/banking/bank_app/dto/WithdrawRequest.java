package com.banking.bank_app.dto;


import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record WithdrawRequest(
        @NotNull(message = "Məbləğ boş ola bilməz")
        @DecimalMin(value = "0.01", message = "Məbləğ 0-dan böyük olmalıdır")
        BigDecimal amount
) {}