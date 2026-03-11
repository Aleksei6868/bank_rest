package ru.gorshkov.bank_rest.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.jspecify.annotations.NonNull;
import ru.gorshkov.bank_rest.entity.enums.CardStatuses;
import ru.gorshkov.bank_rest.util.CardNumberConverter;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@ToString(exclude = {"owner"})
@Table(name = "cards")
public class Card implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Convert(converter = CardNumberConverter.class)
    @Column(name = "card_number", unique = true, nullable = false, length = 16)
    @NotBlank(message = "Номер карты обязателен")
    private String cardNumber;

    @Column(name = "expiry_date", nullable = false)
    @NotNull(message = "Срок действия не может быть null")
    private LocalDate expiryDate;

    @Column(name = "status", nullable = false)
    @Enumerated(EnumType.STRING)
    private CardStatuses status;

    @Column(name = "balance", nullable = false)
    @DecimalMin(value = "0", message = "Баланс не может быть отрицательным")
    private BigDecimal balance;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    @JsonIgnore
    @NotNull(message = "Владелец карты обязателен")
    private User owner;

    public boolean isActive() {
        return getStatus().equals(CardStatuses.ACTIVE);
    }

    public boolean isNotExpired() {
        return LocalDate.now().isBefore(expiryDate);
    }
}
