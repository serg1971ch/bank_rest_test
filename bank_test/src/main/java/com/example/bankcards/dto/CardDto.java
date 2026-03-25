package com.example.bankcards.dto;


import com.example.bankcards.entity.Card;
import lombok.Data;

@Data
public class CardDto {
    private Long id;
    private String maskedCardNumber;
    private String expirationDate;
    private Card.Status status;
    private Double balance;
}