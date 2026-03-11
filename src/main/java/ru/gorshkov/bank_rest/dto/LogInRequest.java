package ru.gorshkov.bank_rest.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Запрос на аутентификацию пользователя")
public record LogInRequest(
        @Schema(description = "Логин пользователя", example = "ivan.ivanov", required = true, minLength = 3, maxLength = 50)
        @NotBlank(message = "Логин обязателен")
        @Size(min = 3, max = 50, message = "Логин должен содержать от 3 до 50 символов")
        String login,

        @Schema(description = "Пароль пользователя", example = "password123", required = true, minLength = 6, format = "password")
        @NotBlank(message = "Пароль обязателен")
        @Size(min = 6, message = "Пароль должен содержать минимум 6 символов")
        String password
) {}