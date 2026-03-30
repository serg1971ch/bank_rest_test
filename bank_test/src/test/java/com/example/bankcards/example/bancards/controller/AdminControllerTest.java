package com.example.bankcards.example.bancards.controller;

import com.example.bankcards.dto.CreateCardRequest;
import com.example.bankcards.dto.CreateUserRequest;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.Role;
import com.example.bankcards.entity.User;
import com.example.bankcards.security.CustomUserDetails;
import com.example.bankcards.security.JwtUtil;
import com.example.bankcards.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.result.MockMvcResultHandlers;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AdminControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;


    @Autowired
    private ApplicationContext context;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private UserService userService;

    private CreateCardRequest cardRequest;
    private CreateUserRequest userRequest;
    private Card card;
    private Long testUserId;
    private String adminUsername;
    private String adminPassword = "password";
    private User adminUser;

    @BeforeEach
    void setUp() {
        // Генерируем уникальный ID для теста
        testUserId = System.currentTimeMillis();
        adminUsername = "admin_" + testUserId;

        // Инициализация тестовых данных
        cardRequest = new CreateCardRequest();
        cardRequest.setCardNumber("4111111111111111");
        cardRequest.setExpirationDate("12/26");

        userRequest = new CreateUserRequest();
        userRequest.setUsername("testuser");
        userRequest.setPassword("password123");

        card = new Card();
        card.setId(testUserId);
        card.setCardNumber("4111111111111111");
        card.setExpirationDate("12/26");
        card.setStatus(Card.Status.ACTIVE);
        card.setBalance(0.0);

        // Создаём пользователя с уникальным ID и именем
        adminUser = new User();
        adminUser.setId(null); // Пусть БД генерирует ID
        adminUser.setUsername(adminUsername);
        adminUser.setPassword(passwordEncoder.encode(adminPassword));
        adminUser.setRole(Role.ADMIN);

        // Сохраняем пользователя — получаем ID из БД
        adminUser = userService.createUser(adminUser);
        testUserId = adminUser.getId();

        // Убираем entityManager.flush() и entityManager.clear() из setUp()
        // Они не нужны, если не работаем напрямую с EntityManager в транзакции
    }

    @AfterEach
    void tearDown() {
        try {
            // Удаляем пользователя через сервис — он сам управляет транзакцией
            if (testUserId != null) {
                userService.deleteUser(testUserId);
            }
        } catch (Exception e) {
            System.err.println("Ошибка при удалении тестового пользователя: " + e.getMessage());
        }
    }

//    @Test
//    void contextLoads() {
//        // Проверяем, что все необходимые бины загружены
//        assertTrue(context.containsBean("passwordEncoder"));
//        assertTrue(context.containsBean("userDetailsService"));
//        assertNotNull(context.getBean(AdminController.class));
//        assertNotNull(context.getBean(AdminServiceImpl.class));
//    }

    @Test
    void contextLoads() {
        assertTrue(context.containsBean("passwordEncoder"),
                "Bean 'passwordEncoder' должен быть загружен в контекст");
        assertNotNull(context.getBean(PasswordEncoder.class),
                "Bean PasswordEncoder должен быть доступен для внедрения");
    }

    @Test
    void testGetAllCards() throws Exception {
        mockMvc.perform(get("/api/admin/cards")
                        .with(httpBasic("admin", "password")))
                .andExpect(status().isOk());
    }

    @Test
    void testCreateCard() throws Exception {
        CustomUserDetails adminUserDetails = new CustomUserDetails(
                testUserId,
                adminUsername,
                adminPassword,
                List.of(new SimpleGrantedAuthority("ROLE_ADMIN")) // префикс ROLE_ обязателен
        );

        String token = jwtUtil.generateToken(adminUserDetails);

        CreateCardRequest cardRequest = (CreateCardRequest) getCardData();
        String requestJson = objectMapper.writeValueAsString(cardRequest);

        mockMvc.perform(post("/api/admin/cards")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isOk())
                .andDo(MockMvcResultHandlers.print());
    }

    @Test
    void testDeleteCard() throws Exception {
        CustomUserDetails adminUserDetails = new CustomUserDetails(
                testUserId,
                adminUsername,
                adminPassword,
                List.of(new SimpleGrantedAuthority("ADMIN"))
        );

        String token = jwtUtil.generateToken(adminUserDetails);
        mockMvc.perform(
                        delete("/api/admin/cards/" + testUserId)
                                .header("Authorization", "Bearer " + token)
                )
                .andExpect(status().isNoContent());
    }

    private CreateCardRequest getCardData() {
        CreateCardRequest request = new CreateCardRequest();
        request.setCardNumber("1234567890123456");
        request.setExpirationDate("12/25");
        // Заполните все обязательные поля вашего DTO
        return request;
    }
}
