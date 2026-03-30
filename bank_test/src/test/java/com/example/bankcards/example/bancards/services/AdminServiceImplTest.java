package com.example.bankcards.example.bancards.services;

import com.example.bankcards.dto.CreateCardRequest;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.Role;
import com.example.bankcards.entity.User;
import com.example.bankcards.exception.CardNotFoundException;
import com.example.bankcards.exception.UserNotFoundException;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.TransferRepository;
import com.example.bankcards.repository.UserRepository;
import com.example.bankcards.service.AdminServiceImpl;
import com.example.bankcards.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdminServiceImplTest {

    @Mock
    private CardRepository cardRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserService userService;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AdminServiceImpl adminService;

    private User user;
    private Card card;
    private Pageable pageable;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);
        user.setUsername("testuser");

        card = new Card();
        card.setId(1L);
        card.setCardNumber("4111111111111111");
        card.setExpirationDate("12/26");
        card.setStatus(Card.Status.ACTIVE);

        pageable = PageRequest.of(0, 10);
    }

    // Тест создания карты
    @Test
    void testCreateCard() {
        when(userService.findById(anyLong())).thenReturn(Optional.of(user));
        when(cardRepository.save(any())).thenReturn(card);

        CreateCardRequest request = new CreateCardRequest();
        request.setCardNumber("4111111111111111");
        request.setExpirationDate("12/26");

        Card createdCard = adminService.createCard(1L, request);
        assertNotNull(createdCard);
        assertEquals(Card.Status.ACTIVE, createdCard.getStatus());
    }

    // Тест обновления статуса карты
    @Test
    void testUpdateCardStatus() {
        when(cardRepository.findById(anyLong())).thenReturn(Optional.of(card));

        adminService.updateCardStatus(1L, Card.Status.BLOCKED);
        assertEquals(Card.Status.BLOCKED, card.getStatus());
    }

    // Тест удаления карты
    @Test
    void testDeleteCard() {
        when(cardRepository.findById(anyLong())).thenReturn(Optional.of(card));

        adminService.deleteCard(1L);
        verify(cardRepository).delete(card);
    }


    @Test
    void testCreateUser() {
        String username = "newuser";
        String password = "testpassword";
        String encodedPassword = "encodedPassword";
        Role role = Role.USER;

        User mockUser = new User();
        mockUser.setUsername(username);
        mockUser.setPassword(encodedPassword);
        mockUser.setRole(role);

        when(passwordEncoder.encode(password))
                .thenReturn(encodedPassword);

        when(userService.createUser(any(User.class)))
                .thenReturn(mockUser);

        User createdUser = adminService.createUser(username, password, role);

        assertNotNull(createdUser);
        assertEquals(username, createdUser.getUsername());
        assertEquals(encodedPassword, createdUser.getPassword());
        assertEquals(role, createdUser.getRole());

        verify(userService).createUser(argThat(user ->
                user.getUsername().equals(username) &&
                        user.getPassword().equals(encodedPassword) &&
                        user.getRole().equals(role)
        ));
    }


    // Тест удаления пользователя
    @Test
    void testDeleteUser() {
        adminService.deleteUser(1L);
        verify(userService).deleteUser(anyLong());
    }


    // Тест обновления роли пользователя
    @Test
    void testUpdateUserRole() {
        when(userService.findById(anyLong()))
                .thenReturn(Optional.of(user));

        Role newRole = Role.ADMIN;

        adminService.updateUserRole(1L, newRole);

        // Проверяем, что роль обновилась
        assertEquals(newRole, user.getRole());

        // Проверяем, что изменения сохранены
        verify(userService).createUser(user);
    }

    @Test
    void testUpdateUserRole_UserNotFound() {
        // 1. Настраиваем мок userService: для любого ID возвращает пустой Optional
        when(userService.findById(anyLong()))
                .thenReturn(Optional.empty());

        // 2. Проверяем, что при вызове updateUserRole выбрасывается UserNotFoundException
        assertThrows(UserNotFoundException.class, () -> {
            adminService.updateUserRole(999L, Role.ADMIN);
        });

        // 3. Проверяем, что userService.findById() вызывался ровно один раз с ID 999
        verify(userService, times(1)).findById(999L);

        // 4. Проверяем, что другие методы не вызывались (если нужно)
        verify(userRepository, never()).save(any(User.class));
    }



    // Тест обработки исключения при создании карты
    @Test
    void testCreateCard_UserNotFound() {
        when(userService.findById(anyLong()))
                .thenReturn(Optional.empty());

        CreateCardRequest request = new CreateCardRequest();
        request.setCardNumber("4111111111111111");
        request.setExpirationDate("12/26");

        assertThrows(UserNotFoundException.class, () -> {
            adminService.createCard(999L, request);
        });
    }

    // Тест обработки исключения при обновлении статуса карты
    @Test
    void testUpdateCardStatus_CardNotFound() {
        when(cardRepository.findById(anyLong()))
                .thenReturn(Optional.empty());

        assertThrows(CardNotFoundException.class, () -> {
            adminService.updateCardStatus(999L, Card.Status.BLOCKED);
        });
    }

    // Тест обработки исключения при удалении карты
    @Test
    void testDeleteCard_CardNotFound() {
        when(cardRepository.findById(anyLong()))
                .thenReturn(Optional.empty());

        assertThrows(CardNotFoundException.class, () -> {
            adminService.deleteCard(999L);
        });
    }
}