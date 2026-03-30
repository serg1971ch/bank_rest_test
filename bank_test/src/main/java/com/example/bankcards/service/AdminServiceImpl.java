package com.example.bankcards.service;

import com.example.bankcards.dto.CreateCardRequest;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.Role;
import com.example.bankcards.entity.User;
import com.example.bankcards.exception.CardNotFoundException;
import com.example.bankcards.exception.UserNotFoundException;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.TransferRepository;
import com.example.bankcards.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AdminServiceImpl implements AdminService {
    private final CardRepository cardRepository;
    private final UserService userService;
    private final TransferRepository transferRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository; // добавлено недостающее поле

    // Создание новой карты
    @Override
    @Transactional
    public Card createCard(Long userId, CreateCardRequest request) {
        User owner = userService.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("Пользователь не найден"));

        Card card = new Card();
        card.setOwner(owner);
        card.setCardNumber(request.getCardNumber());
        card.setExpirationDate(request.getExpirationDate());
        card.setStatus(Card.Status.ACTIVE);

        return cardRepository.save(card);
    }

    @Transactional
    public void updateCardStatus(Long cardId, Card.Status newStatus) {
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new CardNotFoundException("Карта не найдена"));

        card.setStatus(newStatus);
        cardRepository.save(card);
    }

    @Transactional
    public void deleteCard(Long cardId) {
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new CardNotFoundException("Карта не найдена"));

        cardRepository.delete(card);
    }

    @Transactional
    public User createUser(String username, String password, Role roleName) {
        // Проверка на существование пользователя с таким именем
        if (userService.findByUsername(username).isPresent()) {
            throw new IllegalArgumentException("Пользователь с именем " + username + " уже существует");
        }

        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setRole(roleName);
        return userService.createUser(user);
    }

    @Transactional
    public void deleteUser(Long userId) {
        if (userService.existsById(userId)) {
            throw new UserNotFoundException("Пользователь не найден");
        }
       userService.deleteUser(userId);
    }

    @Override
    public void updateUserRole(Long userId, Role newRole) {
        User user = userService.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("Пользователь не найден"));

        user.setRole(newRole);
        userRepository.save(user);
    }

    public Page<Card> getAllCards(Pageable pageable) {
        return cardRepository.findAll(pageable);
    }
}

