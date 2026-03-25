package com.example.bancards.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.mockito.Mockito.*;

import com.example.bankcards.dto.CreateCardRequest;
import com.example.bankcards.dto.CreateUserRequest;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.Role;
import com.example.bankcards.entity.User;
import com.example.bankcards.service.AdminService;
import com.example.bankcards.security.JwtUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class AdminControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AdminService adminService;

    @MockBean
    private JwtUtil jwtUtils;
    @Autowired
    private ObjectMapper objectMapper;
    private CreateCardRequest cardRequest;
    private CreateUserRequest userRequest;
    private Card card;
    private User user;

    @BeforeEach
    void setUp() {
        // Инициализация тестовых данных
        cardRequest = new CreateCardRequest();
        cardRequest.setCardNumber("4111111111111111");
        cardRequest.setExpirationDate("12/26");

        userRequest = new CreateUserRequest();
        userRequest.setUsername("testuser");
        userRequest.setPassword("password123");

        card = new Card();
        card.setId(1L);
        card.setCardNumber("4111111111111111");
        card.setExpirationDate("12/26");
        card.setStatus(Card.Status.ACTIVE);
        card.setBalance(0.0);

        user = new User();
        user.setId(1L);
        user.setUsername("testuser");
        user.setRole(Role.USER);
    }

    @Test
    void testCreateCard() throws Exception {
        when(jwtUtils.extractUserId("Bearer token")).thenReturn(1L);
        when(adminService.createCard(1L, cardRequest)).thenReturn(card);

        mockMvc.perform(post("/api/admin")
                        .header("Authorization", "Bearer token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(cardRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("id").value(1))
                .andExpect(jsonPath("cardNumber").value("4111111111111111"));
    }

    @Test
    void testDeleteCard() throws Exception {
        mockMvc.perform(delete("/api/admin/cards/1")
                        .header("Authorization", "Bearer token"))
                .andExpect(status().isNoContent());
    }
}
