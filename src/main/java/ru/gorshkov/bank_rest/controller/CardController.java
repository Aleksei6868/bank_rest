package ru.gorshkov.bank_rest.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.gorshkov.bank_rest.dto.CardRequestDto;
import ru.gorshkov.bank_rest.dto.CreateCardDto;
import ru.gorshkov.bank_rest.dto.RequestFindCardsForAdminDto;
import ru.gorshkov.bank_rest.dto.RequestFindUserCadrsDto;
import ru.gorshkov.bank_rest.dto.ResponseBalanceDto;
import ru.gorshkov.bank_rest.dto.ResponseCardDto;
import ru.gorshkov.bank_rest.dto.TransferBetweenCardsDto;
import ru.gorshkov.bank_rest.dto.UpdateCardDto;
import ru.gorshkov.bank_rest.entity.User;
import ru.gorshkov.bank_rest.service.CardService;

@Slf4j
@RestController
@RequestMapping("cards")
@RequiredArgsConstructor
public class CardController {

    private final CardService cardService;

    @PostMapping("/my-cards")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<Page<ResponseCardDto>> getMyCardsWithFilters(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody RequestFindUserCadrsDto getUserCardsDto,
            @PageableDefault(size = 5, sort = "expiryDate", direction = Sort.Direction.DESC) Pageable pageable) {
        Long userId = ((User) userDetails).getId();
        return ResponseEntity.ok((cardService.findUserCardsWithFilters(userId, getUserCardsDto, pageable)));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Page<ResponseCardDto>> getAllCardsWisFilters(
            @PageableDefault(size = 5, sort = "expiryDate", direction = Sort.Direction.DESC) Pageable pageable,
            @RequestBody RequestFindCardsForAdminDto requestFindCardsForAdminDto) {
        return ResponseEntity.ok((cardService.findCards(requestFindCardsForAdminDto, pageable)));
    }

    @PostMapping("/userblock")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<ResponseCardDto> blockCardByUser(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody CardRequestDto cardRequestDto) {
        Long userId = ((User) userDetails).getId();
        String cardNumber = cardRequestDto.cardNumber();
        return ResponseEntity.ok(cardService.blockCard(userId, cardNumber));
    }

    @PostMapping("/transfer")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<HttpStatus> transferBetweenCards(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody TransferBetweenCardsDto transferBetweenCards) {
        log.info("Role {}", userDetails.getAuthorities());
        Long userId = ((User) userDetails).getId();
        return cardService.transferBetweenOwnCards(userId, transferBetweenCards);
    }

    @PostMapping("/balance")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<ResponseBalanceDto> getBalance (@AuthenticationPrincipal UserDetails userDetails,
                                                          @RequestBody CardRequestDto cardRequestDto) {
        Long userId = ((User) userDetails).getId();
        return ResponseEntity.ok(cardService.getBalance(userId, cardRequestDto));
    }

    @PostMapping("create")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ResponseCardDto> createCard(@RequestBody CreateCardDto createCardDto) {
        return ResponseEntity.ok(cardService.creatCard(createCardDto));
    }

    @DeleteMapping("/delete")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> deleteCardByCardNumber (@RequestBody CardRequestDto cardRequestDto) {
        if (cardRequestDto.cardNumber() == null || cardRequestDto.cardNumber().isBlank()) {
            return ResponseEntity
                    .badRequest()
                    .body("Card number is required");
        }
        cardService.deleteCardByCardNumber(cardRequestDto);
        return ResponseEntity.ok("Card with number " + cardRequestDto.cardNumber() + " deleted");
    }

    @PatchMapping("/update")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ResponseCardDto> updateCard (@RequestBody UpdateCardDto updateCardDto) {
        return ResponseEntity.ok(cardService.updateCard(updateCardDto));
    }
}

