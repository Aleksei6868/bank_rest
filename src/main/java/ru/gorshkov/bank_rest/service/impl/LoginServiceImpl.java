package ru.gorshkov.bank_rest.service.impl;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.gorshkov.bank_rest.entity.User;
import ru.gorshkov.bank_rest.mapper.UserMapper;
import ru.gorshkov.bank_rest.repository.UserRepository;
import ru.gorshkov.bank_rest.security.jwt.JwtService;
import ru.gorshkov.bank_rest.service.LoginService;

@Slf4j
@Service
@RequiredArgsConstructor
public class LoginServiceImpl implements LoginService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final JwtService jwtService;

    @Override
    public void authentication(String login, String password) {
        log.debug("Попытка аутентификации пользователя: {}", login);

        try {
            authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(login, password));

            log.info("Пользователь '{}' успешно прошел аутентификацию", login);
        } catch (RuntimeException e) {
            log.warn("Неудачная попытка входа для пользователя: {} - Неверные учетные данные", login);
            throw new RuntimeException("Неверное имя пользователя или пароль");
        }
    }

    @Override
    @Transactional(readOnly = true)
    public String createToken(String login) {
        log.debug("Генерация JWT токена для пользователя: {}", login);

        try {
            User user = userRepository.findByLogin(login)
                    .orElseThrow(() -> {
                        log.warn("Пользователь с логином '{}' не найден в базе данных", login);
                        return new EntityNotFoundException("Пользователь с логином " + login + " не найден");
                    });
            String token = jwtService.generateToken(userMapper.toUserJwtDto(user));
            log.info("JWT токен успешно сгенерирован для пользователя: {} (id={})",
                    login, user.getId());
            return token;
        } catch (Exception e) {
            log.error("Ошибка при генерации JWT токена для пользователя: {} - {}",
                    login, e.getMessage(), e);
            throw e;
        }
    }
}
