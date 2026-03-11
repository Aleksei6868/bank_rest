package ru.gorshkov.bank_rest.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Запрос, содержащий номер карты")
public record CardRequestDto(
        @Schema(description = "Номер банковской карты (16 цифр)", example = "1234567890123456",
                required = true, minLength = 16, maxLength = 16, pattern = "^\\d{16}$")
        @NotBlank(message = "Номер карты обязателен")
        String cardNumber) {
}
