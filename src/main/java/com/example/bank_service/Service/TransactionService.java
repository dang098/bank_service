package com.example.bank_service.Service;

import com.example.bank_service.DTO.request.DepositWithdrawRequest;
import com.example.bank_service.DTO.request.TransferRequest;
import com.example.bank_service.DTO.response.PageResponse;
import com.example.bank_service.DTO.response.TransactionResponse;
import com.example.bank_service.Entity.Account;
import com.example.bank_service.Entity.Transaction;
import com.example.bank_service.Exception.AppException;
import com.example.bank_service.Exception.ErrorCode;
import com.example.bank_service.Repository.AccountRepository;
import com.example.bank_service.Repository.TransactionRepository;
import com.example.bank_service.Repository.UserRepository;
import com.example.bank_service.enums.AccountStatus;
import com.example.bank_service.enums.TransactionStatus;
import com.example.bank_service.enums.TransactionType;
import com.example.bank_service.mapper.TransactionMapper;
import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TransactionService {
    TransactionRepository transactionRepository;
    TransactionMapper transactionMapper;
    AccountRepository accountRepository;
    UserRepository userRepository;

    private Account findAndLockAccount(String accNum) {
        var account = accountRepository
                .findByAccNumWithLock(accNum)
                .orElseThrow(() -> new AppException(ErrorCode.ACCOUNT_NOT_FOUND));
        if (account.getStatus() != AccountStatus.ACTIVE) {
            throw new AppException(ErrorCode.ACCOUNT_NOT_ACTIVE);
        }
        return account;
    }

    private void checkOwnershipOrAdmin(Account account) {
        var auth = Optional.ofNullable(SecurityContextHolder.getContext().getAuthentication())
                .orElseThrow(() -> new AppException(ErrorCode.UNAUTHENTICATED));
        boolean isAdmin = auth.getAuthorities().stream().anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
        if (isAdmin) {
            return;
        }
        var user = userRepository
                .findByUserName(auth.getName())
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
        if (user.getCustomer() == null
                || account.getCustomer() == null
                || !user.getCustomer().getId().equals(account.getCustomer().getId())) {
            throw new AppException(ErrorCode.UNAUTHORIZED);
        }
    }

    private TransactionResponse saveTransaction(
            TransactionType transactionType,
            BigDecimal amount,
            Account fromAccount,
            Account toAccount,
            String description) {
        var transaction = Transaction.builder()
                .refCode("TX-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase())
                .transactionType(transactionType)
                .amount(amount)
                .status(TransactionStatus.SUCCESS)
                .description(description)
                .fromAccount(fromAccount)
                .toAccount(toAccount)
                .build();
        return transactionMapper.toTransactionResponse(transactionRepository.save(transaction));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public TransactionResponse deposit(DepositWithdrawRequest request) {
        var account = findAndLockAccount(request.accNum());
        account.setBalance(account.getBalance().add(request.amount()));
        return saveTransaction(TransactionType.DEPOSIT, request.amount(), null, account, request.description());
    }

    @Transactional
    public TransactionResponse withdraw(DepositWithdrawRequest request) {
        var account = findAndLockAccount(request.accNum());
        checkOwnershipOrAdmin(account);
        if (account.getBalance().compareTo(request.amount()) < 0) {
            throw new AppException(ErrorCode.INSUFFICIENT_BALANCE);
        }
        account.setBalance(account.getBalance().subtract(request.amount()));
        return saveTransaction(TransactionType.WITHDRAW, request.amount(), account, null, request.description());
    }

    @Transactional
    public TransactionResponse transfer(TransferRequest request) {
        if (request.fromAccNum().equals(request.toAccNum())) {
            throw new AppException(ErrorCode.SAME_ACCOUNT_TRANSFER);
        }
        Account fromAccount;
        Account toAccount;
        if (request.fromAccNum().compareTo(request.toAccNum()) < 0) {
            fromAccount = findAndLockAccount(request.fromAccNum());
            toAccount = findAndLockAccount(request.toAccNum());
        } else {
            toAccount = findAndLockAccount(request.toAccNum());
            fromAccount = findAndLockAccount(request.fromAccNum());
        }
        checkOwnershipOrAdmin(fromAccount);
        if (fromAccount.getBalance().compareTo(request.amount()) < 0) {
            throw new AppException(ErrorCode.INSUFFICIENT_BALANCE);
        }
        fromAccount.setBalance(fromAccount.getBalance().subtract(request.amount()));
        toAccount.setBalance(toAccount.getBalance().add(request.amount()));
        return saveTransaction(
                TransactionType.TRANSFER, request.amount(), fromAccount, toAccount, request.description());
    }

    @Transactional(readOnly = true)
    public PageResponse<TransactionResponse> history(String accNum, int page, int size) {
        var account =
                accountRepository.findByAccNum(accNum).orElseThrow(() -> new AppException(ErrorCode.ACCOUNT_NOT_FOUND));
        checkOwnershipOrAdmin(account);
        int safePage = Math.max(page, 0);
        int safeSize = Math.clamp(size, 1, 100);
        Pageable pageable =
                PageRequest.of(safePage, safeSize, Sort.by("createdAt").descending());
        var pageData = transactionRepository.searchTransaction(accNum, pageable);
        var data = pageData.getContent().stream()
                .map(transactionMapper::toTransactionResponse)
                .toList();
        return new PageResponse<>(
                pageData.getNumber(), pageData.getSize(), pageData.getTotalPages(), pageData.getTotalElements(), data);
    }
}
