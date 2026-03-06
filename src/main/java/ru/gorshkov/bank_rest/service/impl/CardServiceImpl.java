package ru.gorshkov.bank_rest.service.impl;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.gorshkov.bank_rest.dto.CardRequestDto;
import ru.gorshkov.bank_rest.dto.CreateCardDto;
import ru.gorshkov.bank_rest.dto.RequestFindCardsForAdminDto;
import ru.gorshkov.bank_rest.dto.RequestFindUserCadrsDto;
import ru.gorshkov.bank_rest.dto.ResponseBalanceDto;
import ru.gorshkov.bank_rest.dto.ResponseCardDto;
import ru.gorshkov.bank_rest.dto.TransferBetweenCardsDto;
import ru.gorshkov.bank_rest.dto.UpdateCardDto;
import ru.gorshkov.bank_rest.entity.Card;
import ru.gorshkov.bank_rest.entity.User;
import ru.gorshkov.bank_rest.entity.enums.CardStatuses;
import ru.gorshkov.bank_rest.mapper.CardMapper;
import ru.gorshkov.bank_rest.repository.CardRepository;
import ru.gorshkov.bank_rest.repository.UserRepository;
import ru.gorshkov.bank_rest.service.CardService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Random;

@Slf4j
@Service
@RequiredArgsConstructor
public class CardServiceImpl implements CardService {

    private final CardRepository cardRepository;
    private final UserRepository userRepository;
    private final CardMapper cardMapper;
    private final Random random;

    @Override
    @Transactional(readOnly = true)
    public Page<ResponseCardDto> findUserCardsWithFilters(Long userId, RequestFindUserCadrsDto requestUserCarsDto,
                                                          Pageable pageable) {
        Page<Card> pageCards = cardRepository.findUserCardsWithFilters(userId, requestUserCarsDto.cardNumber(),
                requestUserCarsDto.status(), pageable);
        return pageCards.map(cardMapper::toResponseCardDto);
    }

    @Override
    @Transactional
    public ResponseCardDto creatCard(CreateCardDto createCardDto) {
        Long userId = createCardDto.userId();
        User user = userRepository.findUserById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User is not found"));
        Card card = new Card();
        card.setOwner(user);
        card.setCardNumber((generateCardNumber()));
        card.setBalance(BigDecimal.ZERO);
        card.setExpiryDate(LocalDate.now().plusYears(4));
        card.setStatus(CardStatuses.ACTIVE);

        cardRepository.save(card);

        return cardMapper.toResponseCardDto(card);
    }

    @Override
    @Transactional
    public void deleteCardByCardNumber(CardRequestDto cardRequestDto) {
        cardRepository.deleteByCardNumber(cardRequestDto.cardNumber());
    }

    @Override
    @Transactional
    public ResponseCardDto updateCard(UpdateCardDto updateCardDto) {
        Card card = cardRepository.findByCardNumber(updateCardDto.cardNumber())
                .orElseThrow(() -> new EntityNotFoundException("Card is not found"));
        Optional.ofNullable(updateCardDto.expiryDate()).ifPresent(card::setExpiryDate);
        Optional.ofNullable(updateCardDto.status()).ifPresent(card::setStatus);

        return cardMapper.toResponseCardDto(card);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ResponseCardDto> findCards(RequestFindCardsForAdminDto requestFindCardsForAdminDto, Pageable pageable) {
        Page<Card> allCardsWithFilters = cardRepository.findAllCardsWithFilters(requestFindCardsForAdminDto.userId(),
                requestFindCardsForAdminDto.cardNumber(), requestFindCardsForAdminDto.status(), pageable);
        return allCardsWithFilters.map(cardMapper::toResponseCardDto);
    }

    private String generateCardNumber() {
        final int cardNumberLength = 16;
        StringBuilder cardNumber = new StringBuilder();
        for (int i = 1; i <= cardNumberLength; i++) {
            cardNumber.append(random.nextInt(10));
        }
        Optional<Card> card = cardRepository.findByCardNumber(cardNumber.toString());
        if (card.isPresent()) {
            generateCardNumber();
        }
        return cardNumber.toString();
    }


    @Override
    @Transactional
    public ResponseCardDto blockCard(Long userId, String cardNumber) {
        User user = userRepository.findByIdWithCards(userId)
                .orElseThrow(() -> new EntityNotFoundException("User is not found"));
        Card card = user.getCards().stream()
                .filter(card1 -> card1.getCardNumber().equals(cardNumber))
                .findFirst()
                .orElseThrow(() -> new EntityNotFoundException("Card not found or not owned by user"));

        card.setStatus(CardStatuses.BLOCKED);

        return cardMapper.toResponseCardDto(card);
    }

    @Override
    @Transactional
    public ResponseEntity<HttpStatus> transferBetweenOwnCards(Long userId, TransferBetweenCardsDto transferBetweenCards) {
        User user = userRepository.findByIdWithCards(userId)
                .orElseThrow((() -> new EntityNotFoundException("User not found")));

        Card from = user.getCards()
                .stream()
                .filter(card -> card.getCardNumber().equals(transferBetweenCards.cardNumberFrom()))
                .findFirst()
                .orElseThrow(() -> new EntityNotFoundException("CardFrom not found or not owned by user"));
        Card to = user.getCards()
                .stream()
                .filter(card ->  card.getCardNumber().equals(transferBetweenCards.cardNumberTo()))
                .findFirst()
                .orElseThrow(() -> new EntityNotFoundException("CardTo not found or not owned by user"));

        if(from.isActive() && to.isActive() && from.isNotExpired() && to.isNotExpired()){
            from.setBalance(from.getBalance().subtract(transferBetweenCards.amount()));
            to.setBalance(to.getBalance().add(transferBetweenCards.amount()));
        } else {
            throw new IllegalArgumentException("Both cards must be active and owned by you");
        }
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @Override
    @Transactional
    public ResponseBalanceDto getBalance(Long userId, CardRequestDto cardRequestDto) {
        User user = userRepository.findByIdWithCards(userId)
                .orElseThrow((() -> new EntityNotFoundException("User not found")));

        BigDecimal totalBalance = BigDecimal.ZERO;

        Card card = user.getCards().stream()
                .filter(card1 -> card1.getCardNumber().equals(cardRequestDto.cardNumber()))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Card is not found"));

        List<Card> allUserCards = user.getCards();
        for (Card item : allUserCards) {
            totalBalance = totalBalance.add(item.getBalance());
        }

        return new ResponseBalanceDto(card.getBalance(), totalBalance);
    }
}