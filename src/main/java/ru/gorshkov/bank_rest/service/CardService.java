package ru.gorshkov.bank_rest.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import ru.gorshkov.bank_rest.dto.CardRequestDto;
import ru.gorshkov.bank_rest.dto.CreateCardDto;
import ru.gorshkov.bank_rest.dto.RequestFindCardsForAdminDto;
import ru.gorshkov.bank_rest.dto.RequestFindUserCadrsDto;
import ru.gorshkov.bank_rest.dto.ResponseBalanceDto;
import ru.gorshkov.bank_rest.dto.ResponseCardDto;
import ru.gorshkov.bank_rest.dto.TransferBetweenCardsDto;
import ru.gorshkov.bank_rest.dto.UpdateCardDto;

public interface CardService {

    ResponseCardDto blockCard(Long userId, String cardNumber);

    ResponseEntity<HttpStatus> transferBetweenOwnCards(Long userId, TransferBetweenCardsDto transferBetweenCards);

    ResponseBalanceDto getBalance(Long userId, CardRequestDto cardRequestDto);

    Page<ResponseCardDto> findUserCardsWithFilters(Long userId, RequestFindUserCadrsDto getUserCardsDto, Pageable pageable);

    ResponseCardDto creatCard(CreateCardDto createCardDto);

    void deleteCardByCardNumber(CardRequestDto cardRequestDto);

    ResponseCardDto updateCard(UpdateCardDto updateCardDto);

    Page<ResponseCardDto> findCards(RequestFindCardsForAdminDto requestFindCardsForAdminDto, Pageable pageable);
}


