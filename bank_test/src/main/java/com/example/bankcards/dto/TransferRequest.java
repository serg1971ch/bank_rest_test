package com.example.bankcards.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

// DTO для запроса перевода
@Data
@AllArgsConstructor
@NoArgsConstructor
public class TransferRequest {
    private Long fromCardId;
    private Long toCardId;
    private Double amount;
}



