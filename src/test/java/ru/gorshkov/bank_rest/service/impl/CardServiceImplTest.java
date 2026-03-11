package ru.gorshkov.bank_rest.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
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
import ru.gorshkov.bank_rest.entity.enums.Roles;
import ru.gorshkov.bank_rest.exception.customExceptions.CardExpiredException;
import ru.gorshkov.bank_rest.exception.customExceptions.CardNotActiveException;
import ru.gorshkov.bank_rest.exception.customExceptions.CardNotFoundException;
import ru.gorshkov.bank_rest.exception.customExceptions.NotEnoughBalanceException;
import ru.gorshkov.bank_rest.exception.customExceptions.UserNotFoundException;
import ru.gorshkov.bank_rest.mapper.CardMapper;
import ru.gorshkov.bank_rest.repository.CardRepository;
import ru.gorshkov.bank_rest.repository.UserRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CardServiceImplTest {

    @Mock
    private CardRepository cardRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private CardMapper cardMapper;

    @InjectMocks
    private CardServiceImpl cardService;

    private User testUser;
    private Card testCard;
    private Card testCard2;
    private ResponseCardForAdminDto testResponseCardForAdminDto;
    private CreateCardDto createCardDto;
    private CardRequestDto cardRequestDto;
    private UpdateCardDto updateCardDto;
    private TransferBetweenCardsDto transferDto;
    private RequestFindUserCadrsDto findUserCardsDto;
    private RequestFindCardsForAdminDto findAdminCardsDto;
    private Pageable pageable;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setFirstName("John");
        testUser.setLastName("Doe");
        testUser.setLogin("john.doe");
        testUser.setRoles(List.of(Roles.USER));

        testCard = new Card();
        testCard.setId(1L);
        testCard.setCardNumber("1234567890123456");
        testCard.setExpiryDate(LocalDate.now().plusYears(1));
        testCard.setStatus(CardStatuses.ACTIVE);
        testCard.setBalance(BigDecimal.valueOf(1000));
        testCard.setOwner(testUser);

        testCard2 = new Card();
        testCard2.setId(2L);
        testCard2.setCardNumber("6543210987654321");
        testCard2.setExpiryDate(LocalDate.now().plusYears(1));
        testCard2.setStatus(CardStatuses.ACTIVE);
        testCard2.setBalance(BigDecimal.valueOf(500));
        testCard2.setOwner(testUser);

        testUser.setCards(List.of(testCard, testCard2));

        testResponseCardForAdminDto = new ResponseCardForAdminDto("**** **** **** 3456", testCard.getExpiryDate(),
                testCard.getStatus(), testCard.getBalance(), "John Doe");

        createCardDto = new CreateCardDto(1L);
        cardRequestDto = new CardRequestDto("1234567890123456");

        updateCardDto = new UpdateCardDto("1234567890123456", LocalDate.now().plusYears(2),
                CardStatuses.BLOCKED);

        transferDto = new TransferBetweenCardsDto("1234567890123456", "6543210987654321",
                BigDecimal.valueOf(200));

        findUserCardsDto = new RequestFindUserCadrsDto("1234", CardStatuses.ACTIVE);
        findAdminCardsDto = new RequestFindCardsForAdminDto(1L, "1234", CardStatuses.ACTIVE);
        pageable = PageRequest.of(0, 10);
    }

    @Test
    void findUserCardsWithFilters_ShouldReturnPageOfCards_WhenUserExists() {
        Long userId = 1L;
        Page<Card> cardPage = new PageImpl<>(List.of(testCard));

        when(cardRepository.findUserCardsWithFilters(eq(userId), any(), any(), any(Pageable.class)))
                .thenReturn(cardPage);
        when(cardMapper.toResponseCardForAdminDto(testCard)).thenReturn(testResponseCardForAdminDto);

        Page<ResponseCardForAdminDto> result = cardService.findUserCardsWithFilters(
                userId, findUserCardsDto, pageable);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals(testResponseCardForAdminDto, result.getContent().get(0));
        verify(cardRepository).findUserCardsWithFilters(eq(userId), any(), any(), any(Pageable.class));
    }

    @Test
    void findUserCardsWithFilters_ShouldReturnEmptyPage_WhenNoCardsFound() {
        Long userId = 1L;
        Page<Card> emptyPage = new PageImpl<>(List.of());

        when(cardRepository.findUserCardsWithFilters(eq(userId), any(), any(), any(Pageable.class)))
                .thenReturn(emptyPage);

        Page<ResponseCardForAdminDto> result = cardService.findUserCardsWithFilters(
                userId, findUserCardsDto, pageable);

        assertNotNull(result);
        assertEquals(0, result.getTotalElements());
        assertTrue(result.getContent().isEmpty());
        verify(cardRepository).findUserCardsWithFilters(eq(userId), any(), any(), any(Pageable.class));
    }

    @Test
    void creatCard_ShouldCreateNewCard_WhenUserExists() {
        when(userRepository.findUserById(1L)).thenReturn(Optional.of(testUser));
        when(cardRepository.save(any(Card.class))).thenReturn(testCard);
        when(cardMapper.toResponseCardForAdminDto(any(Card.class))).thenReturn(testResponseCardForAdminDto);

        ResponseCardForAdminDto result = cardService.creatCard(createCardDto);

        assertNotNull(result);
        assertEquals(testResponseCardForAdminDto, result);
        verify(userRepository).findUserById(1L);
        verify(cardRepository).save(any(Card.class));
    }

    @Test
    void creatCard_ShouldThrowUserNotFoundException_WhenUserDoesNotExist() {
        when(userRepository.findUserById(1L)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> {cardService.creatCard(createCardDto);});
        verify(userRepository).findUserById(1L);
        verify(cardRepository, never()).save(any(Card.class));
    }

    @Test
    void deleteCardByCardNumber_ShouldDeleteCard_WhenCardExists() {
        when(cardRepository.existsByCardNumber("1234567890123456")).thenReturn(true);
        doNothing().when(cardRepository).deleteByCardNumber("1234567890123456");

        cardService.deleteCardByCardNumber(cardRequestDto);

        verify(cardRepository).existsByCardNumber("1234567890123456");
        verify(cardRepository).deleteByCardNumber("1234567890123456");
    }

    @Test
    void deleteCardByCardNumber_ShouldThrowCardNotFoundException_WhenCardDoesNotExist() {
        when(cardRepository.existsByCardNumber("1234567890123456")).thenReturn(false);

        assertThrows(CardNotFoundException.class, () -> {
            cardService.deleteCardByCardNumber(cardRequestDto);
        });
        verify(cardRepository).existsByCardNumber("1234567890123456");
        verify(cardRepository, never()).deleteByCardNumber(anyString());
    }

    @Test
    void updateCard_ShouldUpdateCardFields_WhenCardExists() {
        Card existingCard = new Card();
        existingCard.setCardNumber("1234567890123456");
        existingCard.setExpiryDate(LocalDate.now());
        existingCard.setStatus(CardStatuses.ACTIVE);

        when(cardRepository.findByCardNumber("1234567890123456")).thenReturn(Optional.of(existingCard));
        when(cardMapper.toResponseCardForAdminDto(any(Card.class))).thenReturn(testResponseCardForAdminDto);

        ResponseCardForAdminDto result = cardService.updateCard(updateCardDto);

        assertNotNull(result);
        assertEquals(testResponseCardForAdminDto, result);
        assertEquals(updateCardDto.expiryDate(), existingCard.getExpiryDate());
        assertEquals(updateCardDto.status(), existingCard.getStatus());
        verify(cardRepository).findByCardNumber("1234567890123456");
    }

    @Test
    void updateCard_ShouldThrowEntityNotFoundException_WhenCardDoesNotExist() {
        when(cardRepository.findByCardNumber("1234567890123456")).thenReturn(Optional.empty());

        assertThrows(CardNotFoundException.class, () -> {cardService.updateCard(updateCardDto);});
        verify(cardRepository).findByCardNumber("1234567890123456");
        verify(cardMapper, never()).toResponseCardForAdminDto(any());
    }

    @Test
    void findCards_ShouldReturnPageOfCards_WhenFiltersApplied() {
        Page<Card> cardPage = new PageImpl<>(List.of(testCard));

        when(cardRepository.findAllCardsWithFilters(any(), any(), any(), any(Pageable.class)))
                .thenReturn(cardPage);
        when(cardMapper.toResponseCardForAdminDto(testCard)).thenReturn(testResponseCardForAdminDto);

        Page<ResponseCardForAdminDto> result = cardService.findCards(findAdminCardsDto, pageable);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals(testResponseCardForAdminDto, result.getContent().get(0));
        verify(cardRepository).findAllCardsWithFilters(any(), any(), any(), any(Pageable.class));
    }

    @Test
    void findCards_ShouldReturnEmptyPage_WhenNoCardsMatchFilters() {
        Page<Card> emptyPage = new PageImpl<>(List.of());

        when(cardRepository.findAllCardsWithFilters(any(), any(), any(), any(Pageable.class)))
                .thenReturn(emptyPage);

        Page<ResponseCardForAdminDto> result = cardService.findCards(findAdminCardsDto, pageable);

        assertNotNull(result);
        assertEquals(0, result.getTotalElements());
        assertTrue(result.getContent().isEmpty());
        verify(cardRepository).findAllCardsWithFilters(any(), any(), any(), any(Pageable.class));
    }

    @Test
    void blockCard_ShouldBlockCard_WhenCardBelongsToUser() {
        Long userId = 1L;
        String cardNumber = "1234567890123456";

        when(userRepository.findByIdWithCards(userId)).thenReturn(Optional.of(testUser));
        when(cardMapper.toResponseCardForAdminDto(testCard)).thenReturn(testResponseCardForAdminDto);

        ResponseCardForUserDto result = cardService.blockCard(userId, cardNumber);

        assertNotNull(result);
        assertEquals(testResponseCardForAdminDto, result);
        assertEquals(CardStatuses.BLOCKED, testCard.getStatus());
        verify(userRepository).findByIdWithCards(userId);
    }

    @Test
    void blockCard_ShouldThrowCardNotFoundException_WhenCardDoesNotBelongToUser() {
        Long userId = 1L;
        String wrongCardNumber = "9999999999999999";

        when(userRepository.findByIdWithCards(userId)).thenReturn(Optional.of(testUser));

        assertThrows(CardNotFoundException.class, () -> {
            cardService.blockCard(userId, wrongCardNumber);
        });
        verify(userRepository).findByIdWithCards(userId);
    }

    @Test
    void transferBetweenOwnCards_ShouldTransferMoney_WhenAllConditionsMet() {
        Long userId = 1L;
        BigDecimal initialFromBalance = testCard.getBalance();
        BigDecimal initialToBalance = testCard2.getBalance();
        BigDecimal transferAmount = BigDecimal.valueOf(200);

        when(userRepository.findByIdWithCards(userId)).thenReturn(Optional.of(testUser));

        TransferResponseDto result = cardService.transferBetweenOwnCards(userId, transferDto);

        assertNotNull(result);
        assertEquals(initialFromBalance.subtract(transferAmount), result.balanceFrom());
        assertEquals(initialToBalance.add(transferAmount), result.balanceTo());
        assertEquals(transferAmount, result.amount());
        verify(userRepository).findByIdWithCards(userId);
    }

    @Test
    void transferBetweenOwnCards_ShouldThrowNotEnoughBalanceException_WhenInsufficientFunds() {
        Long userId = 1L;
        TransferBetweenCardsDto largeTransfer = new TransferBetweenCardsDto("1234567890123456",
                "6543210987654321", BigDecimal.valueOf(10000)
        );

        when(userRepository.findByIdWithCards(userId)).thenReturn(Optional.of(testUser));

        assertThrows(NotEnoughBalanceException.class, () -> {
            cardService.transferBetweenOwnCards(userId, largeTransfer);
        });
        verify(userRepository).findByIdWithCards(userId);
    }

    @Test
    void transferBetweenOwnCards_ShouldThrowCardNotActiveException_WhenFromCardIsBlocked() {
        Long userId = 1L;
        testCard.setStatus(CardStatuses.BLOCKED);

        when(userRepository.findByIdWithCards(userId)).thenReturn(Optional.of(testUser));

        assertThrows(CardNotActiveException.class, () -> {
            cardService.transferBetweenOwnCards(userId, transferDto);
        });
        verify(userRepository).findByIdWithCards(userId);
    }

    @Test
    void transferBetweenOwnCards_ShouldThrowCardExpiredException_WhenCardIsExpired() {
        Long userId = 1L;
        testCard.setExpiryDate(LocalDate.now().minusDays(1)); // Просрочена

        when(userRepository.findByIdWithCards(userId)).thenReturn(Optional.of(testUser));

        assertThrows(CardExpiredException.class, () -> {cardService.transferBetweenOwnCards(userId, transferDto);});
        verify(userRepository).findByIdWithCards(userId);
    }

    @Test
    void transferBetweenOwnCards_ShouldThrowUserNotFoundException_WhenUserDoesNotExist() {
        Long userId = 999L;
        when(userRepository.findByIdWithCards(userId)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> {cardService.transferBetweenOwnCards(userId, transferDto);});
        verify(userRepository).findByIdWithCards(userId);
    }

    @Test
    void getBalance_ShouldReturnBalances_WhenCardBelongsToUser() {
        Long userId = 1L;
        BigDecimal expectedCardBalance = testCard.getBalance();
        BigDecimal expectedTotalBalance = testCard.getBalance().add(testCard2.getBalance()); // 1000 + 500 = 1500

        when(userRepository.findByIdWithCards(userId)).thenReturn(Optional.of(testUser));

        ResponseBalanceDto result = cardService.getBalance(userId, cardRequestDto);

        assertNotNull(result);
        assertEquals(expectedCardBalance, result.cadrdBalance());
        assertEquals(expectedTotalBalance, result.totalBalance());
        verify(userRepository).findByIdWithCards(userId);
    }

    @Test
    void getBalance_ShouldThrowCardNotFoundException_WhenCardDoesNotBelongToUser() {
        Long userId = 1L;
        CardRequestDto wrongCardRequest = new CardRequestDto("9999999999999999");

        when(userRepository.findByIdWithCards(userId)).thenReturn(Optional.of(testUser));

        assertThrows(CardNotFoundException.class, () -> {
            cardService.getBalance(userId, wrongCardRequest);
        });
        verify(userRepository).findByIdWithCards(userId);
    }

    @Test
    void getBalance_ShouldThrowUserNotFoundException_WhenUserDoesNotExist() {
        Long userId = 999L;
        when(userRepository.findByIdWithCards(userId)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> {
            cardService.getBalance(userId, cardRequestDto);
        });
        verify(userRepository).findByIdWithCards(userId);
    }
}