package ru.gorshkov.bank_rest.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Ответ с JWT токеном после успешной аутентификации")
public record JwtResponse(
        @Schema(description = "Имя пользователя (логин)", example = "ivan.ivanov", required = true)
        String username,

        @Schema(description = "JWT токен для авторизации. Должен передаваться в заголовке Authorization: Bearer <token>",
                example = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiIxMjM0NTY3ODkwIiwibmFtZSI6Ikl2YW4gSXZhbm92I" +
                        "iwiaWF0IjoxNTE2MjM5MDIyfQ",
                required = true)
        String token
) {}