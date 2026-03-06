package ru.gorshkov.bank_rest.dto;

import jakarta.validation.constraints.Size;
import ru.gorshkov.bank_rest.entity.enums.CardStatuses;

public record RequestFindUserCadrsDto(@Size(min = 6, max = 16, message = "Номер карты должен содержать 16 цифр")
                                      String cardNumber,
                                      CardStatuses status) {
}
