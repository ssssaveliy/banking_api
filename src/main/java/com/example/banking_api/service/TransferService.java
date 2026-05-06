package com.example.banking_api.service;

import com.example.banking_api.dto.TransferRequest;
import com.example.banking_api.dto.TransferResponse;
import com.example.banking_api.entity.Account;
import com.example.banking_api.entity.TransferEntity;
import com.example.banking_api.event.TransferCompletedEvent;
import com.example.banking_api.exception.BadRequestException;
import com.example.banking_api.exception.NotFoundException;
import com.example.banking_api.repository.AccountRepository;
import com.example.banking_api.repository.TransferRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TransferService {

    private final AccountRepository accountRepository;
    private final TransferRepository transferRepository;
    private final ApplicationEventPublisher eventPublisher;

    public TransferService(AccountRepository accountRepository,
                           TransferRepository transferRepository,
                           ApplicationEventPublisher eventPublisher) {
        this.accountRepository = accountRepository;
        this.transferRepository = transferRepository;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public TransferResponse transfer(TransferRequest request) {
        if (request.fromAccountId().equals(request.toAccountId())) {
            throw new BadRequestException("Cannot transfer money to the same account");
        }

        Account fromAccount = findAccount(request.fromAccountId());
        Account toAccount = findAccount(request.toAccountId());

        if (!fromAccount.getCurrency().equals(toAccount.getCurrency())) {
            throw new BadRequestException("Cannot transfer money between accounts with different currencies");
        }

        fromAccount.withdraw(request.amount());
        toAccount.deposit(request.amount());

        TransferEntity transfer = new TransferEntity(fromAccount, toAccount, request.amount());
        TransferEntity savedTransfer = transferRepository.save(transfer);

        eventPublisher.publishEvent(new TransferCompletedEvent(
                savedTransfer.getId(),
                fromAccount.getId(),
                toAccount.getId(),
                savedTransfer.getAmount(),
                savedTransfer.getCreatedAt()
        ));

        return TransferResponse.from(savedTransfer);
    }

    private Account findAccount(Long accountId) {
        return accountRepository.findById(accountId)
                .orElseThrow(() -> new NotFoundException("Account " + accountId + " not found"));
    }
}
