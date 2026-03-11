package ru.gorshkov.bank_rest.service;

import org.springframework.data.domain.Page;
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

public interface CardService {

    ResponseCardForUserDto blockCard(Long userId, String cardNumber);

    TransferResponseDto transferBetweenOwnCards(Long userId, TransferBetweenCardsDto transferBetweenCards);

    ResponseBalanceDto getBalance(Long userId, CardRequestDto cardRequestDto);

    Page<ResponseCardForUserDto> findUserCardsWithFilters(Long userId, RequestFindUserCadrsDto getUserCardsDto, Pageable pageable);

    ResponseCardForAdminDto creatCard(CreateCardDto createCardDto);

    void deleteCardByCardNumber(CardRequestDto cardRequestDto);

    ResponseCardForAdminDto updateCard(UpdateCardDto updateCardDto);

    Page<ResponseCardForAdminDto> findCards(RequestFindCardsForAdminDto requestFindCardsForAdminDto, Pageable pageable);
}


