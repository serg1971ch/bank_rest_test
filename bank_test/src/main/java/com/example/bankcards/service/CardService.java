package com.example.bankcards.service;

import com.example.bankcards.dto.CardDto;
import com.example.bankcards.dto.TransferDto;
import com.example.bankcards.entity.Card;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface CardService {
    Page<Card> getUserCards(Long userId, Pageable pageable);
    void blockCard(Long cardId, Optional<Long> userId);
    TransferDto makeTransfer(Long fromCardId, Long toCardId, Double amount, Optional<Long> userId);
    Double getCardBalance(Long cardId, Optional<Long> userId);
    Page<CardDto> getUserCardsDto(Optional<Long> userId, Pageable pageable);
}
