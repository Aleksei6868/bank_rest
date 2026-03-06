package ru.gorshkov.bank_rest.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record TransferBetweenCardsDto(@NotBlank(message = "Номер карты отправителя обязателен")
                                      @Pattern(regexp = "^\\d{16}$", message = "Номер карты должен содержать 16 цифр")
                                      String cardNumberFrom,
                                      @NotBlank(message = "Номер карты отправителя обязателен")
                                      @Pattern(regexp = "^\\d{16}$", message = "Номер карты должен содержать 16 цифр")
                                      String cardNumberTo,
                                      @NotNull(message = "Сумма перевода обязательна")
                                      @Positive(message = "Сумма перевода должна быть положительной")
                                      @DecimalMin(value = "0.01", message = "Минимальная сумма перевода 0.01")
                                      BigDecimal amount) {
}
