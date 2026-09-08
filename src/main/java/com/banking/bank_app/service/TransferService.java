package com.banking.bank_app.service;

import com.banking.bank_app.dto.TransferRequest;
import com.banking.bank_app.dto.TransferResultResponse;

public interface TransferService {
    TransferResultResponse transfer(String fromUsername, TransferRequest request);
}
