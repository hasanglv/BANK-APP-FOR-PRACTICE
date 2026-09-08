package com.banking.bank_app.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record TransferRequest(@NotBlank(message = "Alıcı istifadəçi adı boş ola bilməz")
                              String toUsername,

                              @NotNull @DecimalMin(value = "0.01", message = "Məbləğ 0-dan böyük olmalıdır")
                              BigDecimal amount) {
}
