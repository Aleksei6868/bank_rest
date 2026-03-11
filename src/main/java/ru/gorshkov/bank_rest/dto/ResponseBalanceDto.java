package ru.gorshkov.bank_rest.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;

@Schema(description = "Ответ с информацией о балансе карты и общем балансе пользователя")
public record ResponseBalanceDto(
        @Schema(description = "Баланс запрошенной карты", example = "1500.50", required = true, type = "number")
        BigDecimal cadrdBalance,

        @Schema(description = "Суммарный баланс по всем картам пользователя", example = "3500.75", required = true, type = "number")
        BigDecimal totalBalance
) {}