package com.example.banking_api.service;

import com.example.banking_api.dto.AccountResponse;
import com.example.banking_api.dto.CreateAccountRequest;
import com.example.banking_api.dto.TransactionResponse;
import com.example.banking_api.entity.Account;
import com.example.banking_api.entity.UserEntity;
import com.example.banking_api.exception.NotFoundException;
import com.example.banking_api.repository.AccountRepository;
import com.example.banking_api.repository.TransferRepository;
import com.example.banking_api.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AccountService {

    private final AccountRepository accountRepository;
    private final UserRepository userRepository;
    private final TransferRepository transferRepository;

    public AccountService(AccountRepository accountRepository,
                          UserRepository userRepository,
                          TransferRepository transferRepository) {
        this.accountRepository = accountRepository;
        this.userRepository = userRepository;
        this.transferRepository = transferRepository;
    }

    @Transactional
    public AccountResponse createAccount(CreateAccountRequest request) {
        UserEntity owner = userRepository.findById(request.userId())
                .orElseThrow(() -> new NotFoundException("User " + request.userId() + " not found"));

        Account account = new Account(owner, request.initialBalance(), request.currency());
        Account savedAccount = accountRepository.save(account);
        return AccountResponse.from(savedAccount);
    }

    @Transactional(readOnly = true)
    public AccountResponse getAccount(Long accountId) {
        Account account = findAccount(accountId);
        return AccountResponse.from(account);
    }

    @Transactional(readOnly = true)
    public List<TransactionResponse> getTransactions(Long accountId) {
        if (!accountRepository.existsById(accountId)) {
            throw new NotFoundException("Account " + accountId + " not found");
        }

        return transferRepository.findAllByAccountId(accountId)
                .stream()
                .map(transfer -> TransactionResponse.from(transfer, accountId))
                .toList();
    }

    private Account findAccount(Long accountId) {
        return accountRepository.findById(accountId)
                .orElseThrow(() -> new NotFoundException("Account " + accountId + " not found"));
    }
}
