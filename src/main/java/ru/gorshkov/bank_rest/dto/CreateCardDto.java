package ru.gorshkov.bank_rest.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CreateCardDto(
        @NotNull(message = "ID пользователя обязателен")
        @Positive(message = "ID пользователя должен быть положительным")
        Long userId) {
}
