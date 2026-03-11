package ru.gorshkov.bank_rest.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;

@Schema(description = "Ответ после выполнения перевода между картами")
public record TransferResponseDto(
        @Schema(description = "Новый баланс карты отправителя после перевода", example = "800.50", required = true, type = "number")
        BigDecimal balanceFrom,

        @Schema(description = "Новый баланс карты получателя после перевода", example = "1300.25", required = true, type = "number")
        BigDecimal balanceTo,

        @Schema(description = "Сумма перевода", example = "500.00", required = true, type = "number")
        BigDecimal amount
) {}