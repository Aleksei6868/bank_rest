package ru.gorshkov.bank_rest.dto;

import jakarta.validation.constraints.NotBlank;

public record CardRequestDto(@NotBlank(message = "Номер карты обязателен")
                             String cardNumber) {
}
