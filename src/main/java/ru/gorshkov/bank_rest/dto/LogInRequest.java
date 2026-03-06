package ru.gorshkov.bank_rest.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LogInRequest(@NotBlank(message = "Логин обязателен")
                           @Size(min = 3, max = 50, message = "Логин должен содержать от 3 до 50 символов")
                           String login,
                           @NotBlank(message = "Пароль обязателен")
                           @Size(min = 6, message = "Пароль должен содержать минимум 6 символов")
                           String password) {
}
