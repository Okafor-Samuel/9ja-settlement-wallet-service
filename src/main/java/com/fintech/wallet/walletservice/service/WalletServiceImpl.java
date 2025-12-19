package com.fintech.wallet.walletservice.service;

import com.fintech.wallet.walletservice.dto.request.TransactionRequest;
import com.fintech.wallet.walletservice.dto.request.TransferRequest;
import com.fintech.wallet.walletservice.dto.request.WalletCreateRequest;
import com.fintech.wallet.walletservice.dto.response.TransactionResponse;
import com.fintech.wallet.walletservice.dto.response.TransferResponse;
import com.fintech.wallet.walletservice.dto.response.WalletResponse;
import com.fintech.wallet.walletservice.exception.BadRequestException;
import com.fintech.wallet.walletservice.exception.InsufficientBalanceException;
import com.fintech.wallet.walletservice.exception.NotFoundException;
import com.fintech.wallet.walletservice.model.entity.Transaction;
import com.fintech.wallet.walletservice.model.entity.Wallet;
import com.fintech.wallet.walletservice.model.enums.Currency;
import com.fintech.wallet.walletservice.model.enums.TransactionType;
import com.fintech.wallet.walletservice.repository.TransactionRepository;
import com.fintech.wallet.walletservice.repository.WalletRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class WalletServiceImpl implements WalletService {

    private final WalletRepository walletRepository;
    private final TransactionRepository transactionRepository;

    @Override
    @Transactional
    public WalletResponse createWallet(WalletCreateRequest request) {
        log.info("Creating new wallet with name: {}", request.getWalletName());

        Wallet wallet = Wallet.builder()
                .walletName(request.getWalletName())
                .balance(0L)
                .accountNumber(generateAccountNumber())
                .currency(request.getCurrency() != null ? request.getCurrency() : Currency.USD)
                .build();

        Wallet savedWallet = walletRepository.save(wallet);
        log.info("Wallet created successfully with ID: {}", savedWallet.getId());

        return mapToWalletResponse(savedWallet);
    }


    @Override
    @Transactional
    public TransactionResponse processTransaction(TransactionRequest request) {
        log.info("Processing {} transaction for wallet: {}", request.getType(), request.getWalletId());

        // 1. Idempotency Check: Return existing transaction if key is reused
        return transactionRepository.findByIdempotencyKey(request.getIdempotencyKey())
                .map(existingTransaction -> {
                    log.info("Idempotency key already exists, returning existing transaction");
                    Wallet wallet = walletRepository.findById(existingTransaction.getWalletId())
                            .orElseThrow(() -> new NotFoundException("Wallet not found"));
                    return mapToTransactionResponse(existingTransaction, wallet.getBalance());
                })
                .orElseGet(() -> executeNewTransaction(request));
    }



    @Override
    @Transactional
    public TransferResponse transferFunds(TransferRequest request) {
        log.info("Processing transfer from wallet {} to wallet {}",
                request.getSenderWalletId(), request.getReceiverWalletId());

        // Validate sender and receiver are different
        if (request.getSenderWalletId().equals(request.getReceiverWalletId())) {
            throw new BadRequestException("Cannot transfer to the same wallet");
        }

        // Check for idempotency
        return transactionRepository.findByIdempotencyKey(request.getIdempotencyKey())
                .map(existingTransaction -> {
                    log.info("Transfer idempotency key already exists, returning existing transfer");
                    Wallet sender = walletRepository.findById(request.getSenderWalletId())
                            .orElseThrow(() -> new NotFoundException("Sender wallet not found"));
                    Wallet receiver = walletRepository.findById(request.getReceiverWalletId())
                            .orElseThrow(() -> new NotFoundException("Receiver wallet not found"));

                    return TransferResponse.builder()
                            .transactionId(existingTransaction.getId())
                            .senderWalletId(request.getSenderWalletId())
                            .receiverWalletId(request.getReceiverWalletId())
                            .amount(request.getAmount())
                            .senderNewBalance(sender.getBalance())
                            .receiverNewBalance(receiver.getBalance())
                            .idempotencyKey(request.getIdempotencyKey())
                            .createdAt(existingTransaction.getCreatedAt())
                            .build();
                })
                .orElseGet(() -> executeNewTransfer(request));
    }

    @Override
    @Transactional
    public WalletResponse getWalletDetails(Long walletId) {
        log.info("Fetching wallet details for ID: {}", walletId);

        Wallet wallet = walletRepository.findById(walletId)
                .orElseThrow(() -> new NotFoundException("Wallet not found with ID: " + walletId));

        return mapToWalletResponse(wallet);
    }

    // ==================== PRIVATE HELPER METHODS ====================

    private TransactionResponse executeNewTransaction(TransactionRequest request) {
        // Fetch wallet with pessimistic lock for atomic update
        Wallet wallet = walletRepository.findByIdForUpdate(request.getWalletId())
                .orElseThrow(() -> new NotFoundException("Wallet not found with ID: " + request.getWalletId()));

        // Validate: Prevent negative balance on debit
        if (request.getType() == TransactionType.DEBIT && wallet.getBalance() < request.getAmount()) {
            throw new InsufficientBalanceException(
                    String.format("Insufficient funds. Available: %d, Required: %d",
                            wallet.getBalance(), request.getAmount())
            );
        }

        // Update wallet balance
        long newBalance = request.getType() == TransactionType.CREDIT
                ? wallet.getBalance() + request.getAmount()
                : wallet.getBalance() - request.getAmount();

        wallet.setBalance(newBalance);
        walletRepository.save(wallet);

        // Persist transaction record
        Transaction transaction = Transaction.builder()
                .walletId(wallet.getId())
                .amount(request.getAmount())
                .transactionType(request.getType())
                .idempotencyKey(request.getIdempotencyKey())
                .build();

        Transaction savedTransaction = transactionRepository.save(transaction);
        log.info("Transaction completed successfully. New balance: {}", newBalance);

        return mapToTransactionResponse(savedTransaction, newBalance);
    }

    private TransferResponse executeNewTransfer(TransferRequest request) {
        // Lock both wallets in consistent order (lower ID first) to prevent deadlocks
        Long firstId = Math.min(request.getSenderWalletId(), request.getReceiverWalletId());
        Long secondId = Math.max(request.getSenderWalletId(), request.getReceiverWalletId());

        Wallet firstWallet = walletRepository.findByIdForUpdate(firstId)
                .orElseThrow(() -> new NotFoundException("Wallet not found with ID: " + firstId));
        Wallet secondWallet = walletRepository.findByIdForUpdate(secondId)
                .orElseThrow(() -> new NotFoundException("Wallet not found with ID: " + secondId));

        // Identify sender and receiver
        Wallet sender = request.getSenderWalletId().equals(firstId) ? firstWallet : secondWallet;
        Wallet receiver = request.getReceiverWalletId().equals(firstId) ? firstWallet : secondWallet;

        // Validate sender has sufficient funds
        if (sender.getBalance() < request.getAmount()) {
            throw new InsufficientBalanceException(
                    String.format("Sender has insufficient funds. Available: %d, Required: %d",
                            sender.getBalance(), request.getAmount())
            );
        }

        // Atomic transfer: debit sender, credit receiver
        sender.setBalance(sender.getBalance() - request.getAmount());
        receiver.setBalance(receiver.getBalance() + request.getAmount());

        walletRepository.save(sender);
        walletRepository.save(receiver);

        // Record the transfer transaction
        Transaction transaction = Transaction.builder()
                .walletId(sender.getId())
                .amount(request.getAmount())
                .transactionType(TransactionType.TRANSFER)
                .idempotencyKey(request.getIdempotencyKey())
                .build();

        Transaction savedTransaction = transactionRepository.save(transaction);
        log.info("Transfer completed successfully. Sender new balance: {}, Receiver new balance: {}",
                sender.getBalance(), receiver.getBalance());

        return TransferResponse.builder()
                .transactionId(savedTransaction.getId())
                .senderWalletId(sender.getId())
                .receiverWalletId(receiver.getId())
                .amount(request.getAmount())
                .senderNewBalance(sender.getBalance())
                .receiverNewBalance(receiver.getBalance())
                .idempotencyKey(request.getIdempotencyKey())
                .createdAt(savedTransaction.getCreatedAt())
                .build();
    }

    private TransactionResponse mapToTransactionResponse(Transaction transaction, Long newBalance) {
        return TransactionResponse.builder()
                .id(transaction.getId())
                .walletId(transaction.getWalletId())
                .amount(transaction.getAmount())
                .transactionType(transaction.getTransactionType())
                .idempotencyKey(transaction.getIdempotencyKey())
                .newBalance(newBalance)
                .createdAt(transaction.getCreatedAt())
                .build();
    }

    private WalletResponse mapToWalletResponse(Wallet wallet) {
        return WalletResponse.builder()
                .id(wallet.getId())
                .balance(wallet.getBalance())
                .walletName(wallet.getWalletName())
                .accountNumber(wallet.getAccountNumber())
                .currency(wallet.getCurrency())
                .createdAt(wallet.getCreatedAt())
                .updatedAt(wallet.getUpdatedAt())
                .build();
    }

    private String generateAccountNumber() {
        // Generate a 10-digit account number
        return String.valueOf(1000000000L + (long)(Math.random() * 9000000000L));
    }
}
