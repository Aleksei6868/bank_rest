package ru.gorshkov.bank_rest.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Pattern;
import ru.gorshkov.bank_rest.entity.enums.CardStatuses;
import java.time.LocalDate;

@Schema(description = "Данные для обновления информации о карте")
public record UpdateCardDto(
        @Schema(description = "Номер карты (16 цифр)", example = "1234567890123456", required = true, pattern = "^\\d{16}$", minLength = 16, maxLength = 16)
        @Pattern(regexp = "^\\d{16}$", message = "Номер карты должен содержать 16 цифр")
        String cardNumber,

        @Schema(description = "Новый срок действия карты (должен быть в будущем)", example = "2028-12-31", format = "date")
        @Future(message = "Срок действия должен быть в будущем")
        LocalDate expiryDate,

        @Schema(description = "Новый статус карты", example = "BLOCKED", allowableValues = {"ACTIVE", "BLOCKED", "EXPIRED"})
        CardStatuses status
) {}