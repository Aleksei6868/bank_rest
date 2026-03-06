package ru.gorshkov.bank_rest.util;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import lombok.RequiredArgsConstructor;
import org.jasypt.encryption.StringEncryptor;
import org.springframework.stereotype.Component;

@Converter
@Component
@RequiredArgsConstructor
public class CardNumberConverter implements AttributeConverter<String, String> {

    private final StringEncryptor stringEncryptor;

    @Override
    public String convertToDatabaseColumn(String cardNumber) {
        return stringEncryptor.encrypt(cardNumber);
    }

    @Override
    public String convertToEntityAttribute(String encryptedCardNumber) {
        return stringEncryptor.decrypt(encryptedCardNumber);
    }
}
