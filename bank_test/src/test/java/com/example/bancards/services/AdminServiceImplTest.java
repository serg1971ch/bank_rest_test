package com.example.bancards.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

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
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
class AdminServiceImplTest {

    @Mock
    private CardRepository cardRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private TransferRepository transferRepository;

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
        when(userRepository.findById(anyLong())).thenReturn(Optional.of(user));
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

        when(userRepository.save(any(User.class)))
                .thenReturn(mockUser);

        User createdUser = adminService.createUser(username, password, role);

        assertNotNull(createdUser);
        assertEquals(username, createdUser.getUsername());
        assertEquals(encodedPassword, createdUser.getPassword());
        assertEquals(role, createdUser.getRole());

        verify(userRepository).save(argThat(user ->
                user.getUsername().equals(username) &&
                        user.getPassword().equals(encodedPassword) &&
                        user.getRole().equals(role)
        ));
    }


    // Тест удаления пользователя
    @Test
    void testDeleteUser() {
        adminService.deleteUser(1L);
        verify(userRepository).deleteById(1L);
    }


    // Тест обновления роли пользователя
    @Test
    void testUpdateUserRole() {
        when(userRepository.findById(anyLong()))
                .thenReturn(Optional.of(user));

        Role newRole = Role.ADMIN;

        adminService.updateUserRole(1L, newRole);

        // Проверяем, что роль обновилась
        assertEquals(newRole, user.getRole());

        // Проверяем, что изменения сохранены
        verify(userRepository).save(user);
    }

    @Test
    void testUpdateUserRole_UserNotFound() {
        when(userRepository.findById(anyLong()))
                .thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> {
            adminService.updateUserRole(999L, Role.ADMIN);
        });
    }


    // Тест обработки исключения при создании карты
    @Test
    void testCreateCard_UserNotFound() {
        when(userRepository.findById(anyLong()))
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