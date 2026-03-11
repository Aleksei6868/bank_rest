package ru.gorshkov.bank_rest.repository;

import jakarta.validation.constraints.NotBlank;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.gorshkov.bank_rest.entity.Card;
import ru.gorshkov.bank_rest.entity.enums.CardStatuses;

import java.util.List;
import java.util.Optional;

public interface CardRepository extends JpaRepository<Card, Long> {

    Optional<List<Card>> findByOwnerId(Long userId);

    Page<Card> findByOwnerIdAndCardNumber(Long userId, String cardNamber, Pageable pageable);

    Optional<Card> findByOwnerIdAndCardNumber(Long userId, String cardNamber);

    Optional<Card> findByCardNumber(String cardNumber);

    @Query("SELECT c FROM Card c WHERE c.owner.id = :userId " +
            "AND (:#{#cardNumber == null || #cardNumber.trim().isEmpty()} = true " +
            "     OR c.cardNumber LIKE CONCAT('%', :cardNumber, '%')) " +
            "AND (:status IS NULL OR c.status = :status)")
    Page<Card> findUserCardsWithFilters(@Param("userId") Long userId,
                                        @Param("cardNumber") String cardNumber,
                                        @Param("status") CardStatuses status,
                                        Pageable pageable);

    @Query("SELECT c FROM Card c WHERE " +
            "(:#{#userId == null || #userId.toString().trim().isEmpty()} = true OR c.owner.id = :userId) AND " +
            "(:#{#cardNumber == null || #cardNumber.trim().isEmpty()} = true OR c.cardNumber LIKE CONCAT('%', :cardNumber, '%')) AND " +
            "(:#{#status == null || #status.toString().trim().isEmpty()} = true OR c.status = :status)")
    Page<Card> findAllCardsWithFilters(@Param("userId") Long userId,
                                       @Param("cardNumber") String cardNumber,
                                       @Param("status") CardStatuses status,
                                       Pageable pageable);


    void deleteByCardNumber(String cardNumber);

    boolean existsByCardNumber(String cardNumber);
}

