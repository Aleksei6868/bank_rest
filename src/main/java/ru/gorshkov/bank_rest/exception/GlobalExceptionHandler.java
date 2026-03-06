package ru.gorshkov.bank_rest.exception;

import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.validation.FieldError;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    // ==================== 400 BAD REQUEST ====================

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationExceptions(
            MethodArgumentNotValidException ex) {

        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach(error -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });

        log.warn("Validation error: {}", errors);

        return ResponseEntity
                .badRequest()
                .body(ErrorResponse.builder()
                        .status(400)
                        .message("Ошибка валидации")
                        .code("VALIDATION_ERROR")
                        .errors(errors)
                        .timestamp(LocalDateTime.now())
                        .build());
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorResponse> handleConstraintViolation(
            ConstraintViolationException ex) {

        Map<String, String> errors = new HashMap<>();
        ex.getConstraintViolations().forEach(violation -> {
            String fieldName = violation.getPropertyPath().toString();
            String message = violation.getMessage();
            errors.put(fieldName, message);
        });

        log.warn("Constraint violation: {}", errors);

        return ResponseEntity
                .badRequest()
                .body(ErrorResponse.builder()
                        .status(400)
                        .message("Ошибка валидации")
                        .code("VALIDATION_ERROR")
                        .errors(errors)
                        .timestamp(LocalDateTime.now())
                        .build());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgument(
            IllegalArgumentException ex) {
        log.warn("Illegal argument: {}", ex.getMessage());
        return ResponseEntity
                .badRequest()
                .body(ErrorResponse.builder()
                        .status(400)
                        .message(ex.getMessage())
                        .code("ILLEGAL_ARGUMENT")
                        .timestamp(LocalDateTime.now())
                        .build());
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleHttpMessageNotReadable(
            HttpMessageNotReadableException ex) {
        log.warn("Malformed JSON: {}", ex.getMessage());
        return ResponseEntity
                .badRequest()
                .body(ErrorResponse.builder()
                        .status(400)
                        .message("Неверный формат JSON")
                        .code("MALFORMED_JSON")
                        .timestamp(LocalDateTime.now())
                        .build());
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleMethodArgumentTypeMismatch(
            MethodArgumentTypeMismatchException ex) {
        log.warn("Argument type mismatch: {}", ex.getMessage());
        return ResponseEntity
                .badRequest()
                .body(ErrorResponse.builder()
                        .status(400)
                        .message("Неверный тип аргумента: " + ex.getName())
                        .code("TYPE_MISMATCH")
                        .timestamp(LocalDateTime.now())
                        .build());
    }

    // ==================== БИЗНЕС-ОШИБКИ (400 BAD REQUEST) ====================

    @ExceptionHandler(NotEnoughBalance.class)
    public ResponseEntity<ErrorResponse> handleNotEnoughBalance(NotEnoughBalance ex) {
        log.warn("Not enough balance: {}", ex.getMessage());
        return ResponseEntity
                .badRequest()
                .body(ErrorResponse.builder()
                        .status(400)
                        .message(ex.getMessage())
                        .code("NOT_ENOUGH_BALANCE")
                        .timestamp(LocalDateTime.now())
                        .build());
    }

    @ExceptionHandler(InvalidAmount.class)
    public ResponseEntity<ErrorResponse> handleInvalidAmount(InvalidAmount ex) {
        log.warn("Invalid amount: {}", ex.getMessage());
        return ResponseEntity
                .badRequest()
                .body(ErrorResponse.builder()
                        .status(400)
                        .message(ex.getMessage())
                        .code("INVALID_AMOUNT")
                        .timestamp(LocalDateTime.now())
                        .build());
    }

    @ExceptionHandler(CardNotActive.class)
    public ResponseEntity<ErrorResponse> handleCardNotActive(CardNotActive ex) {
        log.warn("Card not active: {}", ex.getMessage());
        return ResponseEntity
                .badRequest()
                .body(ErrorResponse.builder()
                        .status(400)
                        .message(ex.getMessage())
                        .code("CARD_NOT_ACTIVE")
                        .timestamp(LocalDateTime.now())
                        .build());
    }

    @ExceptionHandler(CardExpired.class)
    public ResponseEntity<ErrorResponse> handleCardExpired(CardExpired ex) {
        log.warn("Card expired: {}", ex.getMessage());
        return ResponseEntity
                .badRequest()
                .body(ErrorResponse.builder()
                        .status(400)
                        .message(ex.getMessage())
                        .code("CARD_EXPIRED")
                        .timestamp(LocalDateTime.now())
                        .build());
    }

    @ExceptionHandler(SameCardTransfer.class)
    public ResponseEntity<ErrorResponse> handleSameCardTransfer(SameCardTransfer ex) {
        log.warn("Same card transfer: {}", ex.getMessage());
        return ResponseEntity
                .badRequest()
                .body(ErrorResponse.builder()
                        .status(400)
                        .message(ex.getMessage())
                        .code("SAME_CARD_TRANSFER")
                        .timestamp(LocalDateTime.now())
                        .build());
    }

    // ==================== 401 UNAUTHORIZED ====================

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ErrorResponse> handleBadCredentials(
            BadCredentialsException ex) {
        log.warn("Bad credentials: {}", ex.getMessage());
        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(ErrorResponse.builder()
                        .status(401)
                        .message("Неверный логин или пароль")
                        .code("INVALID_CREDENTIALS")
                        .timestamp(LocalDateTime.now())
                        .build());
    }

    @ExceptionHandler(InvalidCredentials.class)
    public ResponseEntity<ErrorResponse> handleInvalidCredentials(InvalidCredentials ex) {
        log.warn("Invalid credentials: {}", ex.getMessage());
        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(ErrorResponse.builder()
                        .status(401)
                        .message(ex.getMessage())
                        .code("INVALID_CREDENTIALS")
                        .timestamp(LocalDateTime.now())
                        .build());
    }

    // ==================== 403 FORBIDDEN ====================

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handleAccessDenied(
            AccessDeniedException ex) {
        log.warn("Access denied: {}", ex.getMessage());
        return ResponseEntity
                .status(HttpStatus.FORBIDDEN)
                .body(ErrorResponse.builder()
                        .status(403)
                        .message("Доступ запрещен")
                        .code("ACCESS_DENIED")
                        .timestamp(LocalDateTime.now())
                        .build());
    }

    @ExceptionHandler(AccessDenied.class)
    public ResponseEntity<ErrorResponse> handleAccessDenied(AccessDenied ex) {
        log.warn("Access denied: {}", ex.getMessage());
        return ResponseEntity
                .status(HttpStatus.FORBIDDEN)
                .body(ErrorResponse.builder()
                        .status(403)
                        .message(ex.getMessage())
                        .code("ACCESS_DENIED")
                        .timestamp(LocalDateTime.now())
                        .build());
    }

    // ==================== 404 NOT FOUND ====================

    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleEntityNotFound(
            EntityNotFoundException ex) {
        log.warn("Entity not found: {}", ex.getMessage());
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(ErrorResponse.builder()
                        .status(404)
                        .message(ex.getMessage())
                        .code("NOT_FOUND")
                        .timestamp(LocalDateTime.now())
                        .build());
    }

    @ExceptionHandler(UsernameNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleUsernameNotFound(
            UsernameNotFoundException ex) {
        log.warn("User not found: {}", ex.getMessage());
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(ErrorResponse.builder()
                        .status(404)
                        .message(ex.getMessage())
                        .code("USER_NOT_FOUND")
                        .timestamp(LocalDateTime.now())
                        .build());
    }

    @ExceptionHandler(UserNotFound.class)
    public ResponseEntity<ErrorResponse> handleUserNotFound(UserNotFound ex) {
        log.warn("User not found: {}", ex.getMessage());
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(ErrorResponse.builder()
                        .status(404)
                        .message(ex.getMessage())
                        .code("USER_NOT_FOUND")
                        .timestamp(LocalDateTime.now())
                        .build());
    }

    @ExceptionHandler(CardNotFound.class)
    public ResponseEntity<ErrorResponse> handleCardNotFound(CardNotFound ex) {
        log.warn("Card not found: {}", ex.getMessage());
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(ErrorResponse.builder()
                        .status(404)
                        .message(ex.getMessage())
                        .code("CARD_NOT_FOUND")
                        .timestamp(LocalDateTime.now())
                        .build());
    }

    // ==================== 409 CONFLICT ====================

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handleDataIntegrityViolation(
            DataIntegrityViolationException ex) {
        log.error("Data integrity violation: {}", ex.getMessage());

        String message = "Ошибка целостности данных";
        String code = "DATA_INTEGRITY_VIOLATION";

        if (ex.getMessage().contains("unique constraint") ||
                ex.getMessage().contains("Unique index")) {
            message = "Запись с такими данными уже существует";
            code = "DUPLICATE_ENTRY";
        } else if (ex.getMessage().contains("foreign key")) {
            message = "Невозможно удалить - есть связанные записи";
            code = "FOREIGN_KEY_VIOLATION";
        }

        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(ErrorResponse.builder()
                        .status(409)
                        .message(message)
                        .code(code)
                        .timestamp(LocalDateTime.now())
                        .build());
    }

    @ExceptionHandler(DuplicateCard.class)
    public ResponseEntity<ErrorResponse> handleDuplicateCard(DuplicateCard ex) {
        log.warn("Duplicate card: {}", ex.getMessage());
        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(ErrorResponse.builder()
                        .status(409)
                        .message(ex.getMessage())
                        .code("DUPLICATE_CARD")
                        .timestamp(LocalDateTime.now())
                        .build());
    }

    // ==================== 500 INTERNAL SERVER ERROR ====================

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(
            Exception ex) {
        log.error("Unexpected error occurred: ", ex);
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ErrorResponse.builder()
                        .status(500)
                        .message("Внутренняя ошибка сервера")
                        .code("INTERNAL_ERROR")
                        .timestamp(LocalDateTime.now())
                        .build());
    }
}