package com.example.bancards.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.example.bankcards.dto.CardDto;
import com.example.bankcards.dto.TransferDto;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.Transfer;
import com.example.bankcards.exception.BadRequestException;
import com.example.bankcards.exception.CardNotFoundException;
import com.example.bankcards.exception.ForbiddenException;
import com.example.bankcards.exception.InsufficientFundsException;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.TransferRepository;
import com.example.bankcards.repository.UserRepository;
import com.example.bankcards.service.CardServiceImpl;
import com.example.bankcards.util.CardUtils;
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

import java.util.ArrayList;
import java.util.Date;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
class CardServiceImplTest {

    @Mock
    private CardRepository cardRepository;

    @Mock
    private TransferRepository transferRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CardServiceImpl cardService;

    private Card card1;
    private Card card2;
    private Pageable pageable;

    @BeforeEach
    void setUp() {
        card1 = new Card();
        card1.setId(1L);
        card1.setCardNumber("4111111111111111");
        card1.setExpirationDate("12/26");
        card1.setStatus(Card.Status.ACTIVE);
        card1.setBalance(1000.0);

        card2 = new Card();
        card2.setId(2L);
        card2.setCardNumber("4222222222222222");
        card2.setExpirationDate("12/26");
        card2.setStatus(Card.Status.ACTIVE);
        card2.setBalance(500.0);

        pageable = PageRequest.of(0, 10);
    }

    @Test
    void testGetUserCards() {
        when(cardRepository.findByOwner_Id(anyLong(), any())).thenReturn(
                new PageImpl<>(new ArrayList<>())
        );

        Page<Card> result = cardService.getUserCards(1L, pageable);
        assertNotNull(result);
    }

    @Test
    void testBlockCard() {
        when(cardRepository.findByIdAndOwner_Id(anyLong(), anyLong()))
                .thenReturn(Optional.of(card1));

        cardService.blockCard(1L, 1L);
        verify(cardRepository).save(card1);
        assertEquals(Card.Status.BLOCKED, card1.getStatus());
    }

    @Test
    void testMakeSuccessfulTransfer() {
        when(cardRepository.findByIdAndOwner_Id(anyLong(), anyLong()))
                .thenReturn(Optional.of(card1), Optional.of(card2));

        when(transferRepository.save(any()))
                .thenReturn(new Transfer());

        TransferDto result = cardService.makeTransfer(1L, 2L, 200.0, 1L);
        assertNotNull(result);

        // Проверяем баланс карт после перевода
        assertEquals(800.0, card1.getBalance());
        assertEquals(700.0, card2.getBalance());

        verify(cardRepository).save(card1);
        verify(cardRepository).save(card2);
        verify(transferRepository).save(any());
    }

    // Тест на перевод на ту же карту
    @Test
    void testTransferToSameCard() {
        assertThrows(BadRequestException.class, () -> {
            cardService.makeTransfer(1L, 1L, 200.0, 1L);
        });
    }

    // Тест на отрицательную сумму перевода
    @Test
    void testNegativeTransferAmount() {
        assertThrows(BadRequestException.class, () -> {
            cardService.makeTransfer(1L, 2L, -200.0, 1L);
        });
    }

    // Тест на отсутствие карты отправителя
    @Test
    void testCardSenderNotFound() {
        when(cardRepository.findByIdAndOwner_Id(1L, 1L))
                .thenReturn(Optional.empty());

        assertThrows(CardNotFoundException.class, () -> {
            cardService.makeTransfer(1L, 2L, 200.0, 1L);
        });
    }

    // Тест на отсутствие карты получателя
    @Test
    void testCardReceiverNotFound() {
        when(cardRepository.findByIdAndOwner_Id(1L, 1L))
                .thenReturn(Optional.of(card1));
        when(cardRepository.findByIdAndOwner_Id(2L, 1L))
                .thenReturn(Optional.empty());

        assertThrows(CardNotFoundException.class, () -> {
            cardService.makeTransfer(1L, 2L, 200.0, 1L);
        });
    }

    // Тест на неактивную карту отправителя
    @Test
    void testInactiveSenderCard() {
        card1.setStatus(Card.Status.BLOCKED);
        when(cardRepository.findByIdAndOwner_Id(anyLong(), anyLong()))
                .thenReturn(Optional.of(card1), Optional.of(card2));

        assertThrows(ForbiddenException.class, () -> {
            cardService.makeTransfer(1L, 2L, 200.0, 1L);
        });
    }

    // Тест на неактивную карту получателя
    @Test
    void testInactiveReceiverCard() {
        card2.setStatus(Card.Status.BLOCKED);
        when(cardRepository.findByIdAndOwner_Id(anyLong(), anyLong()))
                .thenReturn(Optional.of(card1), Optional.of(card2));

        assertThrows(ForbiddenException.class, () -> {
            cardService.makeTransfer(1L, 2L, 200.0, 1L);
        });
    }

    // Тест на нехватку средств
    @Test
    void testInsufficientFunds() {
        when(cardRepository.findByIdAndOwner_Id(anyLong(), anyLong()))
                .thenReturn(Optional.of(card1), Optional.of(card2));

        assertThrows(InsufficientFundsException.class, () -> {
            cardService.makeTransfer(1L, 2L, 1500.0, 1L);
        });
    }

    // Тест получения баланса карты
    @Test
    void testGetCardBalance() {
        when(cardRepository.findByIdAndOwner_Id(anyLong(), anyLong()))
                .thenReturn(Optional.of(card1));

        double balance = cardService.getCardBalance(1L, 1L);
        assertEquals(1000.0, balance);
    }
}