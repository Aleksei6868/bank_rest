package ru.gorshkov.bank_rest.dto;

import ru.gorshkov.bank_rest.entity.enums.CardStatuses;
import java.math.BigDecimal;
import java.time.LocalDate;

public record ResponseCardDto(String maskedCardNumber,
                              LocalDate expiryDate,
                              CardStatuses status,
                              BigDecimal balance,
                              String owner) {
}
