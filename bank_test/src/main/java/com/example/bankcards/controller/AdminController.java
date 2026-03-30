package com.example.bankcards.controller;

import com.example.bankcards.config.SecurityConfig;
import com.example.bankcards.dto.CreateCardRequest;
import com.example.bankcards.dto.CreateUserRequest;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.Role;
import com.example.bankcards.entity.User;
import com.example.bankcards.exception.InvalidCardException;
import com.example.bankcards.exception.UserNotFoundException;
import com.example.bankcards.security.JwtUtil;
import com.example.bankcards.service.AdminService;
import com.example.bankcards.util.ErrorResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;
    private final JwtUtil jwtUtils;
    private static final Logger log = LoggerFactory.getLogger(SecurityConfig.class);

    @PostMapping("/cards")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> createCard(
            @Valid @RequestBody CreateCardRequest request,
            @RequestHeader("Authorization") String authorization) {

        try {
            // Извлекаем userId из токена
            Optional<Long> userIdOptional = jwtUtils.extractUserId(authorization);

            // Преобразуем Optional<Long> в Long или выбрасываем исключение
            Long userId = userIdOptional
                    .orElseThrow(() -> new UserNotFoundException("ID пользователя не найден в токене"));

            Card card = adminService.createCard(userId, request);

            return ResponseEntity.ok(card);
        } catch (UserNotFoundException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new ErrorResponse("Пользователь не найден"));
        } catch (InvalidCardException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse("Неверные данные карты"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("Произошла ошибка при создании карты"));
        }
    }


    // Управление статусом карты
    @PutMapping("/cards/{cardId}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> updateCardStatus(@PathVariable Long cardId,
                                              @RequestParam String status) {
        Card.Status newStatus = Card.Status.valueOf(status.toUpperCase());
        adminService.updateCardStatus(cardId, newStatus);
        return ResponseEntity.ok().build();
    }

    // Удаление карты
    @DeleteMapping("/cards/{cardId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deleteCard(@PathVariable Long cardId) {
        adminService.deleteCard(cardId);
        return ResponseEntity.noContent().build();
    }

    // Управление пользователями
    @PostMapping("/users")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> createUser(@Valid @RequestBody CreateUserRequest request) {
        try {
            User user = adminService.createUser(
                    request.getUsername(),
                    request.getPassword(),
                    Role.ADMIN);
            return ResponseEntity.created(URI.create("/api/admin/users/" + user.getId()))
                    .body(user);
        } catch (Exception e) {
            log.error("Ошибка при создании пользователя: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("Ошибка при создании пользователя"));
        }
    }

    @GetMapping("/cards")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> getAllCards(
            @PageableDefault(size = 10, page = 0, sort = "id", direction = Sort.Direction.ASC) Pageable pageable) {
        try {
            Page<Card> cards = adminService.getAllCards(pageable);

            return ResponseEntity.ok(cards);
        } catch (Exception e) {
            log.error("Ошибка при получении списка карт: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("Произошла ошибка при получении карт"));
        }
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidationExceptions(
            MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(error ->
                errors.put(error.getField(), error.getDefaultMessage())
        );
        return ResponseEntity.badRequest().body(errors);
    }
}
