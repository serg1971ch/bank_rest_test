package com.example.bankcards.controller;

import com.example.bankcards.dto.CardDto;
import com.example.bankcards.dto.TransferDto;
import com.example.bankcards.dto.TransferRequest;
import com.example.bankcards.exception.BadRequestException;
import com.example.bankcards.security.JwtUtil;
import com.example.bankcards.service.CardService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;

@RestController
@RequestMapping("/api/cards")
@RequiredArgsConstructor
public class CardController {

    private final CardService cardService;
    private final JwtUtil jwtUtils;

    @GetMapping
    public Page<CardDto> getCards(
            @PageableDefault(page = 0, size = 10) Pageable pageable,
            @RequestHeader("Authorization") String authorization
    ) {
        Optional<Long> userId = jwtUtils.extractUserId(authorization);
        return cardService.getUserCardsDto(userId, pageable);
    }

    @PutMapping("/{cardId}/block")
    public ResponseEntity<Void> blockCard(
            @PathVariable Long cardId,
            @RequestHeader("Authorization") String authorization
    ) {
        Optional<Long> userId = jwtUtils.extractUserId(authorization);
        cardService.blockCard(cardId, userId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{cardId}/balance")
    public ResponseEntity<Double> getCardBalance(
            @PathVariable Long cardId,
            @RequestHeader("Authorization") String authorization
    ) {
        Optional<Long> userId = jwtUtils.extractUserId(authorization);
        Double balance = cardService.getCardBalance(cardId, userId);
        return ResponseEntity.ok(balance);
    }

    @PutMapping("/transfer")
    public ResponseEntity<TransferDto> transferMoney(
            @RequestBody TransferRequest request,
            @RequestHeader("Authorization") String authorization
    ) {
        // Извлекаем ID пользователя из токена
        Optional<Long> userId = jwtUtils.extractUserId(authorization);

        // Валидируем данные запроса
        if (request.getFromCardId().equals(request.getToCardId())) {
            throw new BadRequestException("Нельзя переводить деньги на ту же карту");
        }
        if (request.getAmount() <= 0) {
            throw new BadRequestException("Сумма перевода должна быть положительной");
        }

        // Выполняем перевод
        TransferDto transferDto = cardService.makeTransfer(
                request.getFromCardId(),
                request.getToCardId(),
                request.getAmount(),
                userId
        );

        return ResponseEntity.ok(transferDto);
    }
}


