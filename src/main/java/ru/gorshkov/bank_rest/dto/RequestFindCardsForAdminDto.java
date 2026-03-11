package ru.gorshkov.bank_rest.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import ru.gorshkov.bank_rest.entity.enums.CardStatuses;

@Schema(description = "Запрос для администратора на поиск карт с фильтрацией")
public record RequestFindCardsForAdminDto(
        @Schema(description = "ID пользователя для фильтрации", example = "1", minimum = "1", type = "integer", format = "int64")
        @Positive(message = "ID пользователя должен быть положительным")
        Long userId,

        @Schema(description = "Номер карты для фильтрации (частичное совпадение)", example = "1234", minLength = 6, maxLength = 16)
        @Size(min = 6, max = 16, message = "Номер карты должен содержать 16 цифр")
        String cardNumber,

        @Schema(description = "Статус карты для фильтрации", example = "ACTIVE", allowableValues = {"ACTIVE", "BLOCKED", "EXPIRED"})
        CardStatuses status
) {}