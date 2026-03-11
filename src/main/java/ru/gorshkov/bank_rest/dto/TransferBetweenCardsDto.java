package ru.gorshkov.bank_rest.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

@Schema(description = "Запрос на перевод средств между картами одного пользователя")
public record TransferBetweenCardsDto(
        @Schema(description = "Номер карты отправителя (16 цифр)", example = "1234567890123456", required = true, pattern = "^\\d{16}$", minLength = 16, maxLength = 16)
        @NotBlank(message = "Номер карты отправителя обязателен")
        @Pattern(regexp = "^\\d{16}$", message = "Номер карты должен содержать 16 цифр")
        String cardNumberFrom,

        @Schema(description = "Номер карты получателя (16 цифр)", example = "6543210987654321", required = true, pattern = "^\\d{16}$", minLength = 16, maxLength = 16)
        @NotBlank(message = "Номер карты получателя обязателен")
        @Pattern(regexp = "^\\d{16}$", message = "Номер карты должен содержать 16 цифр")
        String cardNumberTo,

        @Schema(description = "Сумма перевода", example = "500.00", required = true, minimum = "0.01", type = "number")
        @NotNull(message = "Сумма перевода обязательна")
        @Positive(message = "Сумма перевода должна быть положительной")
        @DecimalMin(value = "0.01", message = "Минимальная сумма перевода 0.01")
        BigDecimal amount
) {}