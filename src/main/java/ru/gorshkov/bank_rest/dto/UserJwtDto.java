package ru.gorshkov.bank_rest.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import ru.gorshkov.bank_rest.entity.enums.Roles;
import java.util.List;

@Schema(description = "Данные пользователя, возвращаемые после успешной аутентификации")
public record UserJwtDto(
        @Schema(description = "ID пользователя", example = "1", required = true, type = "integer", format = "int64")
        Long id,

        @Schema(description = "Логин пользователя", example = "ivan.ivanov", required = true)
        String login,

        @Schema(description = "Список ролей пользователя", example = "[\"USER\"]", required = true)
        List<Roles> roles
) {}