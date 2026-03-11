package ru.gorshkov.bank_rest.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Schema(description = "Данные для создания нового пользователя")
public record CreateUserDto(
        @Schema(description = "Имя пользователя", example = "Иван", maxLength = 100)
        @Size(max = 100, message = "Имя не может превышать 100 символов")
        String firstName,
        @Schema(description = "Фамилия пользователя", example = "Иванов", maxLength = 100)
        @Size(max = 100, message = "Фамилия не может превышать 100 символов")
        String lastName,
        @Schema(description = "Логин для входа в систему. Допустимы только латинские буквы, цифры, т" +
                "очки, подчеркивания и дефисы",
                example = "ivan.ivanov", required = true, minLength = 3, maxLength = 50, pattern = "^[a-zA-Z0-9._-]+$")
        @NotBlank(message = "Логин обязателен")
        @Size(min = 3, max = 50, message = "Логин должен содержать от 3 до 50 символов")
        @Pattern(regexp = "^[a-zA-Z0-9._-]+$",
                message = "Логин может содержать только латинские буквы, цифры и символы . _ -")
        String login,
        @Schema(description = "Пароль пользователя. Минимальная длина - 6 символов", example = "Password123",
                required = true, minLength = 6, format = "password")
        @Size(min = 6, message = "Пароль должен содержать минимум 6 символов")
        String password) {
}
