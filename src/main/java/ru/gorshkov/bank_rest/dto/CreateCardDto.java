package ru.gorshkov.bank_rest.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@Schema(description = "Данные для создания новой банковской карты")
public record CreateCardDto(
        @Schema(description = "Идентификатор пользователя, которому будет принадлежать карта", example = "42",
                required = true, minimum = "1", type = "integer", format = "int64")
        @NotNull(message = "ID пользователя обязателен")
        @Positive(message = "ID пользователя должен быть положительным")
        Long userId) {
}
