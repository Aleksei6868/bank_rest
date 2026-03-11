package ru.gorshkov.bank_rest.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import ru.gorshkov.bank_rest.entity.enums.CardStatuses;
import java.math.BigDecimal;
import java.time.LocalDate;

@Schema(description = "Ответ с информацией о банковской карте")
public record ResponseCardForAdminDto(
        @Schema(description = "Маскированный номер карты (показаны только последние 4 цифры)",
                example = "**** **** **** 1234", required = true)
        String maskedCardNumber,

        @Schema(description = "Дата окончания срока действия карты", example = "2027-12-31",
                required = true, format = "date")
        LocalDate expiryDate,

        @Schema(description = "Статус карты", example = "ACTIVE", required = true,
                allowableValues = {"ACTIVE", "BLOCKED", "EXPIRED"})
        CardStatuses status,

        @Schema(description = "Текущий баланс карты", example = "1500.50", required = true, type = "number")
        BigDecimal balance,

        @Schema(description = "Имя и фамилия владельца карты", example = "Иван Иванов", required = true)
        String owner
) {}