package ru.gorshkov.bank_rest.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.gorshkov.bank_rest.dto.JwtResponse;
import ru.gorshkov.bank_rest.dto.LogInRequest;
import ru.gorshkov.bank_rest.service.LoginService;

@RestController
@RequestMapping("/auth/login")
@RequiredArgsConstructor
@Tag(name = "Аутентификация", description = "Эндпоинты для входа в систему")
public class LogInAndCreateUserController {

    private final LoginService loginService;

    @PostMapping
    @Operation(summary = "Вход в систему", description = "Аутентификация пользователя по логину и паролю. Возвращает JWT токен для дальнейшей авторизации.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Успешная аутентификация",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = JwtResponse.class))),
            @ApiResponse(responseCode = "400", description = "Неверный формат запроса"),
            @ApiResponse(responseCode = "401", description = "Неверный логин или пароль")
    })
    public ResponseEntity<JwtResponse> logIn(@RequestBody LogInRequest request) {

        loginService.authentication(request.login(), request.password());

        String token = loginService.createToken(request.login());

        return ResponseEntity.ok().body(new JwtResponse(request.login(), token));
    }
}