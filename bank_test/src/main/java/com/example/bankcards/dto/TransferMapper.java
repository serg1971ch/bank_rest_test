package com.example.bankcards.dto;

import com.example.bankcards.entity.Transfer;

public class TransferMapper {
    public static TransferDto toDto(Transfer transfer) {
        TransferDto dto = new TransferDto();
        dto.setId(transfer.getId());
        dto.setFromCard(transfer.getFromCard());
        dto.setToCard(transfer.getToCard());
        dto.setAmount(transfer.getAmount());
        dto.setTransferDate(transfer.getTransferDate());
        dto.setStatus(TransferDto.Status.SUCCESS);
        return dto;
    }

    public static Transfer fromDto(TransferDto dto) {
        Transfer transfer = new Transfer();
        transfer.setFromCard(dto.getFromCard());
        transfer.setToCard(dto.getToCard());
        transfer.setAmount(dto.getAmount());
        transfer.setTransferDate(dto.getTransferDate());
        return transfer;
    }
}
