package ru.gorshkov.bank_rest.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record DeleteUserDto(@NotBlank(message = "Логин обязателен")
                            @Size(min = 3, max = 50, message = "Логин должен содержать от 3 до 50 символов")
                            @Pattern(regexp = "^[a-zA-Z0-9._-]+$",
                                    message = "Логин может содержать только латинские буквы, цифры и символы . _ -")
                            String login) {
}
