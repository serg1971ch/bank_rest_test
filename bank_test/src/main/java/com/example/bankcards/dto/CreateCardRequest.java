package com.example.bankcards.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class CreateCardRequest {
    @NotBlank
    @Pattern(regexp = "\\d{16}")
    private String cardNumber;

    @NotNull
    @Pattern(regexp = "\\d{2}/\\d{2}")
    private String expirationDate;
}
