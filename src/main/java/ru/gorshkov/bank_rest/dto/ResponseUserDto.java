package ru.gorshkov.bank_rest.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import ru.gorshkov.bank_rest.entity.Card;
import ru.gorshkov.bank_rest.entity.enums.Roles;
import java.util.List;

@Schema(description = "Ответ с информацией о пользователе")
public record ResponseUserDto(
        @Schema(description = "Имя пользователя", example = "Иван", required = true)
        String firstName,

        @Schema(description = "Фамилия пользователя", example = "Иванов", required = true)
        String lastName,

        @Schema(description = "Список карт пользователя")
        List<Card> cards,

        @Schema(description = "Список ролей пользователя", example = "[\"USER\", \"ADMIN\"]", required = true)
        List<Roles> roles
) {}