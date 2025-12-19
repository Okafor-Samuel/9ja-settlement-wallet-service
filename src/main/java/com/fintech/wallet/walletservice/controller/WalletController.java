package com.fintech.wallet.walletservice.controller;

import com.fintech.wallet.walletservice.dto.request.TransactionRequest;
import com.fintech.wallet.walletservice.dto.request.TransferRequest;
import com.fintech.wallet.walletservice.dto.request.WalletCreateRequest;
import com.fintech.wallet.walletservice.dto.response.TransactionResponse;
import com.fintech.wallet.walletservice.dto.response.TransferResponse;
import com.fintech.wallet.walletservice.dto.response.WalletResponse;
import com.fintech.wallet.walletservice.service.WalletService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1")
@RequiredArgsConstructor
@Tag(name = "Wallet Operations", description = "Endpoints for managing wallets and transactions")
public class WalletController {

    private final WalletService walletService;

    @PostMapping("/wallets")
    @Operation(summary = "Create a new wallet")
    public ResponseEntity<WalletResponse> createWallet(@RequestBody @Valid WalletCreateRequest request) {
        return new ResponseEntity<>(walletService.createWallet(request), HttpStatus.CREATED);
    }

    @PostMapping("/transactions")
    @Operation(summary = "Process a credit or debit transaction")
    public ResponseEntity<TransactionResponse> handleTransaction(@RequestBody @Valid TransactionRequest request) {
        return ResponseEntity.ok(walletService.processTransaction(request));
    }

    @PostMapping("/transfers")
    @Operation(summary = "Transfer funds between two wallets atomically")
    public ResponseEntity<TransferResponse> transfer(@RequestBody @Valid TransferRequest request) {
        return ResponseEntity.ok(walletService.transferFunds(request));
    }

    @GetMapping("/wallets/{id}")
    @Operation(summary = "Get wallet details by ID")
    public ResponseEntity<WalletResponse> getWallet(@PathVariable Long id) {
        return ResponseEntity.ok(walletService.getWalletDetails(id));
    }

}
