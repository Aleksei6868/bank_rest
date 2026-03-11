package ru.gorshkov.bank_rest.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import ru.gorshkov.bank_rest.entity.enums.Roles;
import java.util.List;

@Schema(description = "Данные для обновления информации о пользователе")
public record UpdateUserDto(
        @Schema(description = "Новое имя пользователя (только буквы, пробелы и дефисы)", example = "Петр", maxLength = 100)
        @Size(max = 100, message = "Имя не может превышать 100 символов")
        @Pattern(regexp = "^[а-яА-Яa-zA-Z\\s-]*$", message = "Имя может содержать только буквы, пробелы и дефис")
        String firstName,

        @Schema(description = "Новая фамилия пользователя (только буквы, пробелы и дефисы)", example = "Петров", maxLength = 100)
        @Size(max = 100, message = "Фамилия не может превышать 100 символов")
        @Pattern(regexp = "^[а-яА-Яa-zA-ZёЁ\\s-]*$", message = "Фамилия может содержать только буквы, пробелы и дефис")
        String lastName,

        @Schema(description = "Новый логин (только латинские буквы, цифры и символы . _ -)", example = "petr.petrov", pattern = "^[a-zA-Z0-9._-]+$")
        @Pattern(regexp = "^[a-zA-Z0-9._-]+$", message = "Логин может содержать только латинские буквы, цифры и символы . _ -")
        String login,

        @Schema(description = "Новый пароль (минимум 6 символов)", example = "newpassword123", minLength = 6, format = "password")
        @Size(min = 6, message = "Пароль должен содержать минимум 6 символов")
        String password,

        @Schema(description = "Список ролей пользователя", example = "[\"USER\", \"ADMIN\"]", required = true)
        @NotNull(message = "Роль не может быть null")
        @Size(min = 1, message = "Должна быть хотя бы одна роль")
        List<Roles> role
) {}