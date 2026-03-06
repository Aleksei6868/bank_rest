package ru.gorshkov.bank_rest.dto;

import java.math.BigDecimal;

public record ResponseBalanceDto(BigDecimal cadrdBalance,
                                 BigDecimal totalBalance) {
}
