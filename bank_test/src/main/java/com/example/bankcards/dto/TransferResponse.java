package com.example.bankcards.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

// DTO для ответа о переводе
@Data
@AllArgsConstructor
@NoArgsConstructor
public class TransferResponse {
    private Long transferId;
    private Double amount;
    private LocalDateTime transferDate;
    private String status;
}
