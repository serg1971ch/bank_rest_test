package com.example.bankcards.example.bancards.controller;

import com.example.bankcards.controller.CardController;
import com.example.bankcards.dto.CardDto;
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
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ActiveProfiles("test")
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
        objectMapper = new ObjectMapper();
        when(jwtUtils.extractUserId(AUTH_HEADER)).thenReturn(Optional.of(USER_ID));
    }

    // Тест получения списка карт
    @Test
    void testGetCards() throws Exception {
        Page<CardDto> mockPage = new PageImpl<>(List.of(new CardDto()));

        // Используем eq() для первого аргумента
        when(cardService.getUserCardsDto(eq(Optional.of(USER_ID)), any(Pageable.class)))
                .thenReturn(mockPage);

        mockMvc.perform(get("/api/cards")
                        .header("Authorization", AUTH_HEADER))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));
    }

    // Остальные тесты остаются без изменений (при условии корректной работы остальных моков)
}
