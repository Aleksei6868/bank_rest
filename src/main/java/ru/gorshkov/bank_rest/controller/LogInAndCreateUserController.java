package ru.gorshkov.bank_rest.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.gorshkov.bank_rest.dto.JwtResponse;
import ru.gorshkov.bank_rest.dto.LogInRequest;
import ru.gorshkov.bank_rest.service.LoginService;

@RestController
@RequestMapping("/auth/login")
@RequiredArgsConstructor
public class LogInAndCreateUserController {

    private final LoginService loginService;


    @PostMapping
    public ResponseEntity<JwtResponse> logIn(@RequestBody LogInRequest request) {

        loginService.authentication(request.login(), request.password());

        String token = loginService.createToken(request.login());

        return ResponseEntity.ok().body(new JwtResponse(request.login(), token));
    }

}
