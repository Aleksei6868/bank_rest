package ru.gorshkov.bank_rest.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import ru.gorshkov.bank_rest.dto.*;
import ru.gorshkov.bank_rest.entity.User;
import ru.gorshkov.bank_rest.service.CardService;

@RestController
@RequestMapping("cards")
@RequiredArgsConstructor
@Tag(name = "Карты", description = "Управление банковскими картами")
@SecurityRequirement(name = "bearerAuth")
public class CardController {

    private final CardService cardService;

    @PostMapping("/user")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Получить свои карты с фильтрацией",
            description = "Возвращает страницу с картами текущего пользователя с возможностью фильтрации" +
                    " по номеру карты и статусу")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Успешный запрос",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = Page.class))),
            @ApiResponse(responseCode = "400", description = "Неверные параметры запроса"),
            @ApiResponse(responseCode = "401", description = "Не авторизован"),
            @ApiResponse(responseCode = "403", description = "Доступ запрещен")
    })
    public ResponseEntity<Page<ResponseCardForUserDto>> getMyCardsWithFilters(
            @Parameter(hidden = true) @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody RequestFindUserCadrsDto getUserCardsDto,
            @ParameterObject
            @PageableDefault(size = 5, sort = "expiryDate", direction = Sort.Direction.DESC) Pageable pageable) {

        Long userId = ((User) userDetails).getId();
        return ResponseEntity.ok((cardService.findUserCardsWithFilters(userId, getUserCardsDto, pageable)));
    }

    @PostMapping("/admin/all")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Получить все карты с фильтрацией (для администратора)",
            description = "Возвращает страницу со всеми картами с возможностью фильтрации по ID пользователя," +
                    " номеру карты и статусу")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Успешный запрос",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = Page.class))),
            @ApiResponse(responseCode = "400", description = "Неверные параметры запроса"),
            @ApiResponse(responseCode = "401", description = "Не авторизован"),
            @ApiResponse(responseCode = "403", description = "Доступ запрещен")
    })
    public ResponseEntity<Page<ResponseCardForAdminDto>> getAllCardsWithFilters(
            @PageableDefault(size = 5, sort = "expiryDate", direction = Sort.Direction.DESC) Pageable pageable,
            @Valid @RequestBody(required = false) RequestFindCardsForAdminDto requestFindCardsForAdminDto) {

        return ResponseEntity.ok((cardService.findCards(requestFindCardsForAdminDto, pageable)));
    }

    @PostMapping("/user/block")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Заблокировать свою карту", description = "Блокирует карту текущего пользователя по её номеру")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Карта успешно заблокирована",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ResponseCardForAdminDto.class))),
            @ApiResponse(responseCode = "400", description = "Неверные параметры запроса"),
            @ApiResponse(responseCode = "401", description = "Не авторизован"),
            @ApiResponse(responseCode = "403", description = "Доступ запрещен"),
            @ApiResponse(responseCode = "404", description = "Карта не найдена")
    })
    public ResponseEntity<ResponseCardForUserDto> blockCardByUser(
            @Parameter(hidden = true) @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody CardRequestDto cardRequestDto) {

        Long userId = ((User) userDetails).getId();
        String cardNumber = cardRequestDto.cardNumber();
        return ResponseEntity.ok(cardService.blockCard(userId, cardNumber));
    }

    @PostMapping("/user/transfer")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Перевод между своими картами", description = "Осуществляет перевод средств между " +
            "двумя картами текущего пользователя")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Перевод успешно выполнен",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = TransferResponseDto.class))),
            @ApiResponse(responseCode = "400", description = "Неверные параметры запроса или недостаточно средств"),
            @ApiResponse(responseCode = "401", description = "Не авторизован"),
            @ApiResponse(responseCode = "403", description = "Доступ запрещен"),
            @ApiResponse(responseCode = "404", description = "Карта не найдена")
    })
    public ResponseEntity<TransferResponseDto> transferBetweenCards(
            @Parameter(hidden = true) @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody TransferBetweenCardsDto transferBetweenCards) {
        Long userId = ((User) userDetails).getId();
        return ResponseEntity.ok(cardService.transferBetweenOwnCards(userId, transferBetweenCards));
    }

    @PostMapping("/user/balance")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Получить баланс карты",
            description = "Возвращает баланс указанной карты и суммарный баланс по всем картам пользователя")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Успешный запрос",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ResponseBalanceDto.class))),
            @ApiResponse(responseCode = "400", description = "Неверные параметры запроса"),
            @ApiResponse(responseCode = "401", description = "Не авторизован"),
            @ApiResponse(responseCode = "403", description = "Доступ запрещен"),
            @ApiResponse(responseCode = "404", description = "Карта не найдена")
    })
    public ResponseEntity<ResponseBalanceDto> getBalance (
            @Parameter(hidden = true) @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody CardRequestDto cardRequestDto) {
        Long userId = ((User) userDetails).getId();
        return ResponseEntity.ok(cardService.getBalance(userId, cardRequestDto));
    }

    @PostMapping("/admin/create")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Создать новую карту (для администратора)",
            description = "Создает новую карту для указанного пользователя")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Карта успешно создана",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ResponseCardForAdminDto.class))),
            @ApiResponse(responseCode = "400", description = "Неверные параметры запроса"),
            @ApiResponse(responseCode = "401", description = "Не авторизован"),
            @ApiResponse(responseCode = "403", description = "Доступ запрещен"),
            @ApiResponse(responseCode = "404", description = "Пользователь не найден")
    })
    public ResponseEntity<ResponseCardForAdminDto> createCard(@Valid @RequestBody CreateCardDto createCardDto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(cardService.creatCard(createCardDto));
    }

    @DeleteMapping("/admin/delete")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Удалить карту по номеру (для администратора)",
            description = "Удаляет карту с указанным номером")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Карта успешно удалена"),
            @ApiResponse(responseCode = "400", description = "Неверные параметры запроса"),
            @ApiResponse(responseCode = "401", description = "Не авторизован"),
            @ApiResponse(responseCode = "403", description = "Доступ запрещен"),
            @ApiResponse(responseCode = "404", description = "Карта не найдена")
    })
    public ResponseEntity<Void> deleteCardByCardNumber (@Valid @RequestBody CardRequestDto cardRequestDto) {
        cardService.deleteCardByCardNumber(cardRequestDto);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/admin/update")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Обновить данные карты (для администратора)",
            description = "Обновляет срок действия и/или статус карты")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Карта успешно обновлена",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ResponseCardForAdminDto.class))),
            @ApiResponse(responseCode = "400", description = "Неверные параметры запроса"),
            @ApiResponse(responseCode = "401", description = "Не авторизован"),
            @ApiResponse(responseCode = "403", description = "Доступ запрещен"),
            @ApiResponse(responseCode = "404", description = "Карта не найдена")
    })
    public ResponseEntity<ResponseCardForAdminDto> updateCard (@Valid @RequestBody UpdateCardDto updateCardDto) {
        return ResponseEntity.ok(cardService.updateCard(updateCardDto));
    }
}