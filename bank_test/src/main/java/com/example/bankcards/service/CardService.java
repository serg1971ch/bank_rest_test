package com.example.bankcards.service;

import com.example.bankcards.dto.CardDto;
import com.example.bankcards.dto.TransferDto;
import com.example.bankcards.entity.Card;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface CardService {
    Page<Card> getUserCards(Long userId, Pageable pageable);
    void blockCard(Long cardId, Long userId);
    TransferDto makeTransfer(Long fromCardId, Long toCardId, Double amount, Long userId);
    Double getCardBalance(Long cardId, Long userId);
    Page<CardDto> getUserCardsDto(Long userId, Pageable pageable);
}
