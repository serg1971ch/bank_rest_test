package com.example.bankcards.util;

public class CardUtils {

    // Метод для маскировки номера карты
    public static String maskCardNumber(String cardNumber) {
        if (cardNumber == null || cardNumber.length() < 16) {
            return cardNumber;
        }
        return "**** **** **** " + cardNumber.substring(cardNumber.length() - 4);
    }

    // Валидация формата срока действия
    public static boolean isValidExpirationDate(String expirationDate) {
        return expirationDate.matches("\\d{2}/\\d{2}");
    }
}
