package com.ledgerflow.backend.wallet;

import com.ledgerflow.backend.exception.DuplicateException;
import com.ledgerflow.backend.exception.FundingException;
import com.ledgerflow.backend.exception.NotFoundException;
import com.ledgerflow.backend.transaction.CreateTransactionRequest;
import com.ledgerflow.backend.transaction.Transaction;
import com.ledgerflow.backend.user.User;
import com.ledgerflow.backend.user.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class WalletServiceTest {
    @Mock
    UserRepository userRepository;
    @Mock
    WalletRepository walletRepository;
    @Mock
    FundingHistoryRepository fundingHistoryRepository;
    @InjectMocks
    WalletService walletService;
    @AfterEach
    public void clearContext(){SecurityContextHolder.clearContext();}
    @Test
    void addFundSuccess()
    {
        User user = new User();
        user.setId(UUID.randomUUID());
        user.setUsername("yass");
        user.setEmail("yass@email.com");
        user.setPassword("yass123456");
        user.setNumber("0623345678");
        user.setAdresse("casaaaaaablaancaa");
        Wallet wallet = new Wallet();
        wallet.setId(UUID.randomUUID());
        wallet.setAmount(BigDecimal.ZERO);
        user.setWallet(wallet);
        Authentication authentication = new UsernamePasswordAuthenticationToken("yass@email.com",null, List.of(new SimpleGrantedAuthority("ROLE_"+"user")));
        SecurityContextHolder.getContext().setAuthentication(authentication);
        UUID key = UUID.randomUUID();
        when(walletRepository.findByIdForUpdate(user.getWallet().getId())).thenReturn(Optional.of(wallet));
        when(fundingHistoryRepository.findByIdempotencyKey(key)).thenReturn(Optional.empty());
        when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.of(user));
        assertDoesNotThrow(()->walletService.fund(key,BigDecimal.TEN));
    }
    @Test
    void addFundExceedAmount()
    {
        User user = new User();
        user.setId(UUID.randomUUID());
        user.setUsername("yass");
        user.setEmail("yass@email.com");
        user.setPassword("yass123456");
        user.setNumber("0623345678");
        user.setAdresse("casaaaaaablaancaa");
        Wallet wallet = new Wallet();
        wallet.setId(UUID.randomUUID());
        wallet.setAmount(BigDecimal.TWO);
        user.setWallet(wallet);
        Authentication authentication = new UsernamePasswordAuthenticationToken("yass@email.com",null, List.of(new SimpleGrantedAuthority("ROLE_"+"user")));
        SecurityContextHolder.getContext().setAuthentication(authentication);
        UUID key = UUID.randomUUID();
        when(walletRepository.findByIdForUpdate(user.getWallet().getId())).thenReturn(Optional.of(wallet));
        when(fundingHistoryRepository.findByIdempotencyKey(key)).thenReturn(Optional.empty());
        when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.of(user));
        assertThrows(FundingException.class,()->walletService.fund(key,BigDecimal.valueOf(1111111111111.99)));
    }
    @Test
    void addFundMoreThanTwoDecimalPlaces()
    {
        User user = new User();
        user.setId(UUID.randomUUID());
        user.setUsername("yass");
        user.setEmail("yass@email.com");
        user.setPassword("yass123456");
        user.setNumber("0623345678");
        user.setAdresse("casaaaaaablaancaa");
        Wallet wallet = new Wallet();
        wallet.setId(UUID.randomUUID());
        wallet.setAmount(BigDecimal.TWO);
        user.setWallet(wallet);
        Authentication authentication = new UsernamePasswordAuthenticationToken("yass@email.com",null, List.of(new SimpleGrantedAuthority("ROLE_"+"user")));
        SecurityContextHolder.getContext().setAuthentication(authentication);
        UUID key = UUID.randomUUID();
        when(walletRepository.findByIdForUpdate(user.getWallet().getId())).thenReturn(Optional.of(wallet));
        when(fundingHistoryRepository.findByIdempotencyKey(key)).thenReturn(Optional.empty());
        when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.of(user));
        assertThrows(FundingException.class,()->walletService.fund(key,BigDecimal.valueOf(1111111111.999)));
    }
    @Test
    void addFundNull()
    {
        User user = new User();
        user.setId(UUID.randomUUID());
        user.setUsername("yass");
        user.setEmail("yass@email.com");
        user.setPassword("yass123456");
        user.setNumber("0623345678");
        user.setAdresse("casaaaaaablaancaa");
        Wallet wallet = new Wallet();
        wallet.setId(UUID.randomUUID());
        wallet.setAmount(BigDecimal.TWO);
        user.setWallet(wallet);
        Authentication authentication = new UsernamePasswordAuthenticationToken("yass@email.com",null, List.of(new SimpleGrantedAuthority("ROLE_"+"user")));
        SecurityContextHolder.getContext().setAuthentication(authentication);
        UUID key = UUID.randomUUID();
        when(walletRepository.findByIdForUpdate(user.getWallet().getId())).thenReturn(Optional.of(wallet));
        when(fundingHistoryRepository.findByIdempotencyKey(key)).thenReturn(Optional.empty());
        when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.of(user));
        assertThrows(FundingException.class,()->walletService.fund(key,BigDecimal.valueOf(1111111111.999)));
    }
    @Test
    void addFundZero()
    {
        User user = new User();
        user.setId(UUID.randomUUID());
        user.setUsername("yass");
        user.setEmail("yass@email.com");
        user.setPassword("yass123456");
        user.setNumber("0623345678");
        user.setAdresse("casaaaaaablaancaa");
        Wallet wallet = new Wallet();
        wallet.setId(UUID.randomUUID());
        wallet.setAmount(BigDecimal.TWO);
        user.setWallet(wallet);
        Authentication authentication = new UsernamePasswordAuthenticationToken("yass@email.com",null, List.of(new SimpleGrantedAuthority("ROLE_"+"user")));
        SecurityContextHolder.getContext().setAuthentication(authentication);
        UUID key = UUID.randomUUID();
        when(walletRepository.findByIdForUpdate(user.getWallet().getId())).thenReturn(Optional.of(wallet));
        when(fundingHistoryRepository.findByIdempotencyKey(key)).thenReturn(Optional.empty());
        when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.of(user));
        assertThrows(FundingException.class,()->walletService.fund(key,BigDecimal.valueOf(0)));
    }
    @Test
    void addFundNegative()
    {
        User user = new User();
        user.setId(UUID.randomUUID());
        user.setUsername("yass");
        user.setEmail("yass@email.com");
        user.setPassword("yass123456");
        user.setNumber("0623345678");
        user.setAdresse("casaaaaaablaancaa");
        Wallet wallet = new Wallet();
        wallet.setId(UUID.randomUUID());
        wallet.setAmount(BigDecimal.TWO);
        user.setWallet(wallet);
        Authentication authentication = new UsernamePasswordAuthenticationToken("yass@email.com",null, List.of(new SimpleGrantedAuthority("ROLE_"+"user")));
        SecurityContextHolder.getContext().setAuthentication(authentication);
        UUID key = UUID.randomUUID();
        when(walletRepository.findByIdForUpdate(user.getWallet().getId())).thenReturn(Optional.of(wallet));
        when(fundingHistoryRepository.findByIdempotencyKey(key)).thenReturn(Optional.empty());
        when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.of(user));
        assertThrows(FundingException.class,()->walletService.fund(key,BigDecimal.valueOf(-1)));
    }
    @Test
    void addFundDuplicateIdempontencyKey()
    {
        User user = new User();
        user.setId(UUID.randomUUID());
        user.setUsername("yass");
        user.setEmail("yass@email.com");
        user.setPassword("yass123456");
        user.setNumber("0623345678");
        user.setAdresse("casaaaaaablaancaa");
        Wallet wallet = new Wallet();
        wallet.setId(UUID.randomUUID());
        wallet.setAmount(BigDecimal.TWO);
        user.setWallet(wallet);
        Authentication authentication = new UsernamePasswordAuthenticationToken("yass@email.com",null, List.of(new SimpleGrantedAuthority("ROLE_"+"user")));
        SecurityContextHolder.getContext().setAuthentication(authentication);
        UUID key = UUID.randomUUID();
        when(walletRepository.findByIdForUpdate(user.getWallet().getId())).thenReturn(Optional.of(wallet));
        when(fundingHistoryRepository.findByIdempotencyKey(key)).thenReturn(Optional.empty());
        when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.of(user));
        when(fundingHistoryRepository.findByIdempotencyKey(key)).thenReturn(Optional.of(new Funding()));
        assertThrows(DuplicateException.class,()->walletService.fund(key,BigDecimal.valueOf(1111111111.99)));
    }
}

//public void fund(UUID key, BigDecimal amount)
//{
//
//    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
//    User user = userRepository.findByEmail(authentication.getName()).orElseThrow(()->new NotFoundException("user not found"));
//    Wallet wallet = walletRepository.findByIdForUpdate(user.getWallet().getId()).orElseThrow(()->new NotFoundException("wallet not found"));
//    Optional<Funding> checkFund = fundingHistoryRepository.findByIdempotencyKey(key);
//
//    if(amount.abs().compareTo(MAX_AMOUNT) > 0)
//    {
//        throw new FundingException("the amount exceed the max amount");
//    }
//    if(amount.scale()>2)
//    {
//        throw  new FundingException("the amount has more than 2 decimal places");
//    }
//    if(amount == null || amount.compareTo(BigDecimal.ZERO) == 0 || amount.compareTo(BigDecimal.ZERO) == -1)
//    {
//        throw new FundingException("the amount must be positive no zero value");
//    }
//    if(checkFund.isPresent())
//    {
//        throw  new DuplicateException("Transaction already made");
//    }
//    wallet.setAmount(amount);
//    walletRepository.save(wallet);
//    Funding fund = new Funding();
//    fund.setAmount(amount);
//    fund.setUser(user);
//    fund.setIdempotencyKey(key);
//    fundingHistoryRepository.save(fund);
//
//}
