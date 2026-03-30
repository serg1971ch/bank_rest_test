package com.example.bankcards.service;

import com.example.bankcards.dto.CardDto;
import com.example.bankcards.dto.TransferDto;
import com.example.bankcards.dto.TransferMapper;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.Transfer;
import com.example.bankcards.exception.BadRequestException;
import com.example.bankcards.exception.CardNotFoundException;
import com.example.bankcards.exception.ForbiddenException;
import com.example.bankcards.exception.InsufficientFundsException;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.TransferRepository;
import com.example.bankcards.repository.UserRepository;
import com.example.bankcards.util.CardUtils;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Optional;

@Service
public class CardServiceImpl implements CardService {
    @Autowired
    private CardRepository cardRepository;

    @Autowired
    private TransferRepository transferRepository;

    @Autowired
    private UserService userService;

    public Page<Card> getUserCards(Long userId, Pageable pageable) {
        return cardRepository.findByOwner_Id(Optional.ofNullable(userId), pageable);
    }

    public void blockCard(Long cardId, Optional<Long> userId) {
        Card card = cardRepository.findByIdAndOwner_Id(cardId, userId)
                .orElseThrow(() -> new RuntimeException("Карта не найдена"));

        if (card.getStatus() == Card.Status.BLOCKED) {
            throw new RuntimeException("Карта уже заблокирована");
        }

        card.setStatus(Card.Status.BLOCKED);
        cardRepository.save(card);
    }

    @Transactional
    public TransferDto makeTransfer(Long fromCardId, Long toCardId, Double amount, Optional<Long> userId) {
        // Валидация параметров
        if (fromCardId.equals(toCardId)) {
            throw new BadRequestException("Нельзя переводить деньги на ту же карту");
        }
        if (amount <= 0) {
            throw new BadRequestException("Сумма перевода должна быть положительной");
        }

        // Получение карт
        Card fromCard = cardRepository.findByIdAndOwner_Id(fromCardId, userId)
                .orElseThrow(() -> new CardNotFoundException("Карта отправителя не найдена"));

        Card toCard = cardRepository.findByIdAndOwner_Id(toCardId, userId)
                .orElseThrow(() -> new CardNotFoundException("Карта получателя не найдена"));

        // Проверка статуса карт
        if (fromCard.getStatus() != Card.Status.ACTIVE) {
            throw new ForbiddenException("Карта отправителя неактивна");
        }
        if (toCard.getStatus() != Card.Status.ACTIVE) {
            throw new ForbiddenException("Карта получателя неактивна");
        }

        // Проверка баланса
        if (fromCard.getBalance() < amount) {
            throw new InsufficientFundsException("Недостаточно средств на карте отправителя");
        }

        // Обновление баланса
        fromCard.setBalance(fromCard.getBalance() - amount);
        toCard.setBalance(toCard.getBalance() + amount);

        // Сохранение изменений
        cardRepository.save(fromCard);
        cardRepository.save(toCard);

        Transfer transfer = new Transfer();
        transfer.setFromCard(fromCard);
        transfer.setToCard(toCard);
        transfer.setAmount(amount);
        transfer.setTransferDate(new Date());

        Transfer savedTransfer = transferRepository.save(transfer);

        return TransferMapper.toDto(savedTransfer);
    }


    public Double getCardBalance(Long cardId, Optional<Long> userId) {
        Card card = cardRepository.findByIdAndOwner_Id(cardId, userId)
                .orElseThrow(() -> new RuntimeException("Карта не найдена"));
        return card.getBalance();
    }

    @Override
    public Page<CardDto> getUserCardsDto(Optional<Long> userId, Pageable pageable) {
        Page<Card> cards = cardRepository.findByOwner_Id(userId, pageable);
        return cards.map(card -> {
            CardDto dto = new CardDto();
            dto.setId(card.getId());
            dto.setMaskedCardNumber(CardUtils.maskCardNumber(card.getCardNumber()));
            dto.setExpirationDate(card.getExpirationDate());
            dto.setStatus(card.getStatus());
            dto.setBalance(card.getBalance());
            return dto;
        });
    }
}
