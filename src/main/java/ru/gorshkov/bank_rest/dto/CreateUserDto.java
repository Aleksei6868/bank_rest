package ru.gorshkov.bank_rest.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateUserDto(@Size(max = 100, message = "Имя не может превышать 100 символов")
                            String firstName,
                            @Size(max = 100, message = "Фамилия не может превышать 100 символов")
                            String lastName,
                            @NotBlank(message = "Логин обязателен")
                            @Size(min = 3, max = 50, message = "Логин должен содержать от 3 до 50 символов")
                            @Pattern(regexp = "^[a-zA-Z0-9._-]+$",
                                    message = "Логин может содержать только латинские буквы, цифры и символы . _ -")
                            String login,
                            @Size(min = 6, message = "Пароль должен содержать минимум 6 символов")
                            String password) {
}
