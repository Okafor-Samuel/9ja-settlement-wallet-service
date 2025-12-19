package com.fintech.wallet.walletservice.service;

import com.fintech.wallet.walletservice.dto.request.TransactionRequest;
import com.fintech.wallet.walletservice.dto.request.TransferRequest;
import com.fintech.wallet.walletservice.dto.request.WalletCreateRequest;
import com.fintech.wallet.walletservice.dto.response.ResponseResult;
import com.fintech.wallet.walletservice.dto.response.TransactionResponse;
import com.fintech.wallet.walletservice.dto.response.TransferResponse;
import com.fintech.wallet.walletservice.dto.response.WalletResponse;

public interface WalletService {
    WalletResponse createWallet(WalletCreateRequest request);

    TransactionResponse processTransaction(TransactionRequest request);

    TransferResponse transferFunds(TransferRequest request);

    WalletResponse getWalletDetails(Long walletId);}
