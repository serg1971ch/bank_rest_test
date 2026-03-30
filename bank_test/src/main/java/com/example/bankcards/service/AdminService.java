package com.example.bankcards.service;

import com.example.bankcards.dto.CreateCardRequest;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.Role;
import com.example.bankcards.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface AdminService {
    void updateCardStatus(Long cardId, Card.Status newStatus);
    void deleteCard(Long cardId);
    void deleteUser(Long userId);
    void updateUserRole(Long userId, Role newRole);
    Page<Card> getAllCards(Pageable pageable);

    // Исправленный метод — Long вместо Optional<Long>
    Card createCard(Long userId, CreateCardRequest request);

    User createUser(String username, String password, Role roleName);
}

