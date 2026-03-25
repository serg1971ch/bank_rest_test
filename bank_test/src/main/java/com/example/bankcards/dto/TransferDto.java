package com.example.bankcards.dto;

import com.example.bankcards.entity.Card;
import lombok.Data;

import java.util.Date;

@Data
public class TransferDto {
    private Long id;
    private Card fromCard;
    private Card toCard;
    private Double amount;
    private Date transferDate;
    private Status status;

    public enum Status {
        SUCCESS,
        FAILED
    }
}

