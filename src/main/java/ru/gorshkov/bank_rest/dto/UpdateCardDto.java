package ru.gorshkov.bank_rest.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Pattern;
import ru.gorshkov.bank_rest.entity.enums.CardStatuses;

import java.time.LocalDate;

public record UpdateCardDto(@Pattern(regexp = "^\\d{16}$", message = "Номер карты должен содержать 16 цифр")
                            String cardNumber,
                            @Future(message = "Срок действия должен быть в будущем")
                            LocalDate expiryDate,
                            CardStatuses status
) {
}
