package ru.gorshkov.bank_rest.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.gorshkov.bank_rest.dto.CardRequestDto;
import ru.gorshkov.bank_rest.dto.CreateCardDto;
import ru.gorshkov.bank_rest.dto.RequestFindCardsForAdminDto;
import ru.gorshkov.bank_rest.dto.RequestFindUserCadrsDto;
import ru.gorshkov.bank_rest.dto.ResponseBalanceDto;
import ru.gorshkov.bank_rest.dto.ResponseCardForAdminDto;
import ru.gorshkov.bank_rest.dto.ResponseCardForUserDto;
import ru.gorshkov.bank_rest.dto.TransferBetweenCardsDto;
import ru.gorshkov.bank_rest.dto.TransferResponseDto;
import ru.gorshkov.bank_rest.dto.UpdateCardDto;
import ru.gorshkov.bank_rest.entity.Card;
import ru.gorshkov.bank_rest.entity.User;
import ru.gorshkov.bank_rest.entity.enums.CardStatuses;
import ru.gorshkov.bank_rest.exception.customExceptions.CardExpiredException;
import ru.gorshkov.bank_rest.exception.customExceptions.CardNotActiveException;
import ru.gorshkov.bank_rest.exception.customExceptions.CardNotFoundException;
import ru.gorshkov.bank_rest.exception.customExceptions.NotEnoughBalanceException;
import ru.gorshkov.bank_rest.exception.customExceptions.UserNotFoundException;
import ru.gorshkov.bank_rest.mapper.CardMapper;
import ru.gorshkov.bank_rest.repository.CardRepository;
import ru.gorshkov.bank_rest.repository.UserRepository;
import ru.gorshkov.bank_rest.service.CardService;
import ru.gorshkov.bank_rest.util.CardNumberConverter;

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
    private final CardNumberConverter cardNumberConverter;

    @Override
    @Transactional(readOnly = true)
    public Page<ResponseCardForUserDto> findUserCardsWithFilters(Long userId, RequestFindUserCadrsDto requestUserCarsDto,
                                                                 Pageable pageable) {
        Page<Card> pageCards = cardRepository.findUserCardsWithFilters(userId, requestUserCarsDto.cardNumber(),
                requestUserCarsDto.status(), pageable);
        return pageCards.map(cardMapper::toResponseCardForUserDto);
    }

    @Override
    @Transactional
    public ResponseCardForAdminDto creatCard(CreateCardDto createCardDto) {
        Long userId = createCardDto.userId();

        User user = userRepository.findUserById(userId)
                .orElseThrow(() -> new UserNotFoundException("Пользователь с " + userId + " не найден"));

        Card card = new Card();
        card.setOwner(user);
        card.setCardNumber((generateCardNumber()));
        card.setBalance(BigDecimal.ZERO);
        card.setExpiryDate(LocalDate.now().plusYears(4));
        card.setStatus(CardStatuses.ACTIVE);

        cardRepository.save(card);

        return cardMapper.toResponseCardForAdminDto(card);
    }

    @Override
    @Transactional
    public void deleteCardByCardNumber(CardRequestDto cardRequestDto) {
        if(cardRequestDto.cardNumber().isEmpty() || cardRequestDto.cardNumber().isBlank()) {
            throw new CardNotFoundException("Карта с номером " + cardRequestDto.cardNumber()
                    + " не найдена");
        }
        if(!cardRepository.existsByCardNumber(cardRequestDto.cardNumber())) {
            throw new CardNotFoundException("Карта с номером " + cardRequestDto.cardNumber()
                    + " не найдена");
        }
        cardRepository.deleteByCardNumber(cardRequestDto.cardNumber());
    }

    @Override
    @Transactional
    public ResponseCardForAdminDto updateCard(UpdateCardDto updateCardDto) {
        Card card = cardRepository.findByCardNumber(updateCardDto.cardNumber())
                .orElseThrow(() -> new CardNotFoundException("Карта с номером " + updateCardDto.cardNumber()
                        + " не найдена"));
        Optional.ofNullable(updateCardDto.expiryDate()).ifPresent(card::setExpiryDate);
        Optional.ofNullable(updateCardDto.status()).ifPresent(card::setStatus);

        return cardMapper.toResponseCardForAdminDto(card);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ResponseCardForAdminDto> findCards(RequestFindCardsForAdminDto requestFindCardsForAdminDto, Pageable pageable) {
        Page<Card> allCardsWithFilters = cardRepository.findAllCardsWithFilters(requestFindCardsForAdminDto.userId(),
                requestFindCardsForAdminDto.cardNumber(), requestFindCardsForAdminDto.status(), pageable);
        return allCardsWithFilters.map(cardMapper::toResponseCardForAdminDto);
    }

    private String generateCardNumber() {
        final int cardNumberLength = 16;
        StringBuilder cardNumber = new StringBuilder();
        Random random = new Random();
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
    public ResponseCardForUserDto blockCard(Long userId, String cardNumber) {
        User user = userRepository.findByIdWithCards(userId)
                .orElseThrow(() -> new UserNotFoundException("Пользователь с " + userId + " не найден"));
        Card card = user.getCards().stream()
                .filter(card1 -> card1.getCardNumber().equals(cardNumber))
                .findFirst()
                .orElseThrow(() -> new CardNotFoundException("Карта с номером " + cardNumber
                        + " не найдена"));

        card.setStatus(CardStatuses.BLOCKED);

        return cardMapper.toResponseCardForUserDto(card);
    }

    @Override
    @Transactional
    public TransferResponseDto transferBetweenOwnCards(Long userId, TransferBetweenCardsDto transferBetweenCards) {
//        User user = userRepository.findByIdWithCards(userId)
//                .orElseThrow((() -> new UserNotFoundException("Пользователь с " + userId + " не найден")));
//        Card from = user.getCards()
//                .stream()
//                .filter(card -> card.getCardNumber().equals(transferBetweenCards.cardNumberFrom()))
//                .findFirst()
//                .orElseThrow(() -> new CardNotFoundException("Карта с номером " + transferBetweenCards.cardNumberFrom()
//                        + " не найдена"));
//        Card to = user.getCards()
//                .stream()
//                .filter(card -> card.getCardNumber().equals(transferBetweenCards.cardNumberTo()))
//                .findFirst()
//                .orElseThrow(() -> new CardNotFoundException(("Карта с номером " + transferBetweenCards.cardNumberTo()
//                        + " не найдена")));

        Card from = cardRepository.findByCardNumber(cardNumberConverter.convertToDatabaseColumn(transferBetweenCards.cardNumberFrom()))
                .orElseThrow(() -> new CardNotFoundException("Карта с номером " + transferBetweenCards.cardNumberFrom()
                        + " не найдена"));

        Card to = cardRepository.findByCardNumber(cardNumberConverter.convertToDatabaseColumn(transferBetweenCards.cardNumberTo()))
                .orElseThrow(() -> new CardNotFoundException("Карта с номером " + transferBetweenCards.cardNumberTo()
                        + " не найдена"));

        if (!from.isActive() || !to.isActive()) {
            throw new CardNotActiveException("Одна из карт неактивна");
        }

        if (!from.isNotExpired() || !to.isNotExpired()) {
            throw new CardExpiredException("Срок действия одной из карт истек");
        }

        if (from.getBalance().compareTo(transferBetweenCards.amount()) < 0) {
            throw new NotEnoughBalanceException("На карте " + transferBetweenCards.cardNumberFrom()
                    + " недостаточно средств");
        }

        from.setBalance(from.getBalance().subtract(transferBetweenCards.amount()));
        to.setBalance(to.getBalance().add(transferBetweenCards.amount()));

        cardRepository.save(from);
        cardRepository.save(to);

        return new TransferResponseDto(from.getBalance(),
                to.getBalance(),
                transferBetweenCards.amount());
    }

    @Override
    @Transactional
    public ResponseBalanceDto getBalance(Long userId, CardRequestDto cardRequestDto) {
        User user = userRepository.findByIdWithCards(userId)
                .orElseThrow((() -> new UserNotFoundException("Пользователь с " + userId + " не найден")));

        BigDecimal totalBalance = BigDecimal.ZERO;

        Card card = user.getCards().stream()
                .filter(card1 -> card1.getCardNumber().equals(cardRequestDto.cardNumber()))
                .findFirst()
                .orElseThrow(() -> new CardNotFoundException("Карта с номером " + cardRequestDto.cardNumber()
                        + " не найдена"));

        List<Card> allUserCards = user.getCards();
        for (Card item : allUserCards) {
            totalBalance = totalBalance.add(item.getBalance());
        }

        return new ResponseBalanceDto(card.getBalance(), totalBalance);
    }
}