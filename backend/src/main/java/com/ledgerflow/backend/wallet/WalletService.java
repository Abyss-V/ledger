package com.ledgerflow.backend.wallet;

import com.ledgerflow.backend.exception.DuplicateException;
import com.ledgerflow.backend.exception.FundingException;
import com.ledgerflow.backend.exception.NotFoundException;
import com.ledgerflow.backend.user.User;
import com.ledgerflow.backend.user.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import javax.swing.text.html.Option;
import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

@Service
public class WalletService {
    private final WalletRepository walletRepository;
    private final UserRepository userRepository;
    private static final BigDecimal MAX_AMOUNT = new BigDecimal("999999999999.99");
    private final FundingHistoryRepository fundingHistoryRepository;
    public WalletService(WalletRepository walletRepository, UserRepository userRepository, FundingHistoryRepository fundingHistoryRepository) {
        this.walletRepository = walletRepository;
        this.userRepository = userRepository;
        this.fundingHistoryRepository = fundingHistoryRepository;
    }
    public Wallet wallet()
    {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User user = userRepository.findByEmail(authentication.getName()).orElseThrow(()->new NotFoundException("user not found"));
        Wallet wallet = walletRepository.findById(user.getWallet().getId()).orElseThrow(()->new NotFoundException("wallet not found"));
        return wallet;
    }
    @Transactional
    public void fund(UUID key, BigDecimal amount)
    {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User user = userRepository.findByEmail(authentication.getName()).orElseThrow(()->new NotFoundException("user not found"));
        Wallet wallet = walletRepository.findByIdForUpdate(user.getWallet().getId()).orElseThrow(()->new NotFoundException("wallet not found"));
        Optional<Funding> checkFund = fundingHistoryRepository.findByUserAndIdempotencyKey(user,key);
        if(amount == null)
        {
            throw new FundingException("Please provide an amount");
        }
        if(amount.abs().compareTo(MAX_AMOUNT) > 0)
        {
            throw new FundingException("the amount exceed the max amount");
        }
        if(amount.scale()>2)
        {
            throw  new FundingException("the amount has more than 2 decimal places");
        }
        if(amount.compareTo(BigDecimal.ZERO) == 0 || amount.compareTo(BigDecimal.ZERO) == -1)
        {
            throw new FundingException("the amount must be positive no zero value");
        }
        if(checkFund.isPresent())
        {
            throw  new DuplicateException("Transaction already made");
        }
        wallet.setAmount(wallet.getAmount().add(amount));
        walletRepository.save(wallet);
        Funding fund = new Funding();
        fund.setAmount(amount);
        fund.setUser(user);
        fund.setIdempotencyKey(key);
        fundingHistoryRepository.save(fund);

    }
}
