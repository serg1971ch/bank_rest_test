package com.example.bancards.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.mockito.Mockito.*;

import com.example.bankcards.controller.CardController;
import com.example.bankcards.dto.CardDto;
import com.example.bankcards.dto.TransferDto;
import com.example.bankcards.dto.TransferRequest;
import com.example.bankcards.security.JwtUtil;
import com.example.bankcards.service.CardService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

@SpringBootTest
@AutoConfigureMockMvc
class CardControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Mock
    private CardService cardService;

    @Mock
    private JwtUtil jwtUtils;

    @Autowired
    private ObjectMapper objectMapper;

    @InjectMocks
    private CardController cardController;

    private static final String AUTH_HEADER = "Bearer token";
    private static final Long USER_ID = 1L;
    private static final Long CARD_ID = 1L;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        when(jwtUtils.extractUserId(AUTH_HEADER)).thenReturn(USER_ID);
    }

    // Тест получения списка карт
    @Test
    void testGetCards() throws Exception {
        Page<CardDto> mockPage = new PageImpl<>(List.of(new CardDto()));
        when(cardService.getUserCardsDto(USER_ID, any(Pageable.class)))
                .thenReturn(mockPage);

        mockMvc.perform(get("/api/cards")
                        .header("Authorization", AUTH_HEADER))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));
    }

    // Тест блокировки карты
    @Test
    void testBlockCard() throws Exception {
        mockMvc.perform(put("/api/cards/{cardId}/block", CARD_ID)
                        .header("Authorization", AUTH_HEADER))
                .andExpect(status().isNoContent());
    }

    // Тест получения баланса карты
    @Test
    void testGetCardBalance() throws Exception {
        Double balance = 1000.0;
        when(cardService.getCardBalance(CARD_ID, USER_ID))
                .thenReturn(balance);

        mockMvc.perform(get("/api/cards/{cardId}/balance", CARD_ID)
                        .header("Authorization", AUTH_HEADER))
                .andExpect(status().isOk())
                .andExpect(content().string(balance.toString()));
    }

    // Тест успешного перевода денег
    @Test
    void testTransferMoney() throws Exception {
        TransferRequest request = new TransferRequest();
        request.setFromCardId(1L);
        request.setToCardId(2L);
        request.setAmount(500.0);

        TransferDto transferDto = new TransferDto();
        when(cardService.makeTransfer(anyLong(), anyLong(), anyDouble(), anyLong()))
                .thenReturn(transferDto);

        mockMvc.perform(put("/api/cards/transfer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                        .header("Authorization", AUTH_HEADER))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.fromCardId").value(1L))
                .andExpect(jsonPath("$.toCardId").value(2L))
                .andExpect(jsonPath("$.amount").value(500.0));
    }

    // Тест обработки ошибки при переводе на ту же карту
    @Test
    void testTransferSameCardError() throws Exception {
        TransferRequest request = new TransferRequest();
        request.setFromCardId(1L);
        request.setToCardId(1L); // Одинаковые ID карт
        request.setAmount(500.0);

        mockMvc.perform(put("/api/cards/transfer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                        .header("Authorization", AUTH_HEADER))
                .andExpect(status().isBadRequest());
    }

    // Тест обработки ошибки при отрицательной сумме
    @Test
    void testTransferNegativeAmountError() throws Exception {
        TransferRequest request = new TransferRequest();
        request.setFromCardId(1L);
        request.setToCardId(2L);
        request.setAmount(-100.0); // Отрицательная сумма

        mockMvc.perform(put("/api/cards/transfer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                        .header("Authorization", AUTH_HEADER))
                .andExpect(status().isBadRequest());
    }

    // Тест обработки ошибки при нулевой сумме
    @Test
    void testTransferZeroAmountError() throws Exception {
        TransferRequest request = new TransferRequest();
        request.setFromCardId(1L);
        request.setToCardId(2L);
        request.setAmount(0.0); // Нулевая сумма

        mockMvc.perform(put("/api/cards/transfer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                        .header("Authorization", AUTH_HEADER))
                .andExpect(status().isBadRequest());
    }
}
