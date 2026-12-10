package com.ledgerflow.backend.transaction;

import com.ledgerflow.backend.exception.DuplicateException;
import com.ledgerflow.backend.exception.NotFoundException;
import com.ledgerflow.backend.exception.TransactionException;
import com.ledgerflow.backend.user.User;
import com.ledgerflow.backend.user.UserRepository;
import com.ledgerflow.backend.wallet.Wallet;
import com.ledgerflow.backend.wallet.WalletRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.function.Executable;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
@ExtendWith(MockitoExtension.class)
public class TransactionServiceTest {
    @Mock
    TransactionRepository transactionRepository;
    @Mock
    UserRepository userRepository;
    @Mock
    WalletRepository walletRepository;
    @InjectMocks
    TransactionService transactionService;
    @AfterEach
    void clearContext(){
        SecurityContextHolder.clearContext();
    }
    @Test
    void transactionSuccess()
    {
        User sender = new User();
        sender.setId(UUID.randomUUID());
        sender.setUsername("yass");
        sender.setEmail("yass@email.com");
        sender.setPassword("yass123456");
        sender.setNumber("0623345678");
        sender.setAdresse("casaaaaaablaancaa");
        User receiver = new User();
        receiver.setId(UUID.randomUUID());
        receiver.setUsername("yasso");
        receiver.setEmail("yasso@email.com");
        receiver.setPassword("yass123456");
        receiver.setNumber("0623345677");
        receiver.setAdresse("casaaaaaablaancaa");
        Wallet walletSender = new Wallet();
        walletSender.setAmount(BigDecimal.TEN);

        Wallet walletReceiver= new Wallet();
        walletReceiver.setAmount(BigDecimal.TEN);
        sender.setWallet(walletSender);
        receiver.setWallet(walletReceiver);
        Authentication authentication = new UsernamePasswordAuthenticationToken("yass@email.com",null, List.of(new SimpleGrantedAuthority("ROLE_"+"user")));
        SecurityContextHolder.getContext().setAuthentication(authentication);
        CreateTransactionRequest createTransactionRequest = new CreateTransactionRequest(receiver.getUsername(),BigDecimal.TWO,"test");
        UUID key = UUID.randomUUID();
        when(transactionRepository.findByIdempotencyKey(key)).thenReturn(Optional.empty());
        when(userRepository.findByEmail(sender.getEmail())).thenReturn(Optional.of(sender));
        when(userRepository.findByUsername(receiver.getUsername())).thenReturn(Optional.of(receiver));
        when(walletRepository.findByIdForUpdate(sender.getWallet().getId())).thenReturn(Optional.of(walletSender));
        when(walletRepository.findByIdForUpdate(receiver.getWallet().getId())).thenReturn(Optional.of(walletReceiver));
        Transaction t =  new Transaction();
        when(transactionRepository.save(any(Transaction.class))).thenReturn(t);
        Transaction transaction = transactionService.makeTransaction(key,createTransactionRequest);
        assertEquals(transaction,t);

    }
    @Test
    void transactionDuplicateIdempotencyKey()
    {
        User sender = new User();
        sender.setId(UUID.randomUUID());
        sender.setUsername("yass");
        sender.setEmail("yass@email.com");
        sender.setPassword("yass123456");
        sender.setNumber("0623345678");
        sender.setAdresse("casaaaaaablaancaa");
        User receiver = new User();
        receiver.setId(UUID.randomUUID());
        receiver.setUsername("yasso");
        receiver.setEmail("yasso@email.com");
        receiver.setPassword("yass123456");
        receiver.setNumber("0623345677");
        receiver.setAdresse("casaaaaaablaancaa");
        Wallet walletSender = new Wallet();
        walletSender.setAmount(BigDecimal.TEN);

        Wallet walletReceiver= new Wallet();
        walletReceiver.setAmount(BigDecimal.TEN);
        sender.setWallet(walletSender);
        receiver.setWallet(walletReceiver);
        Authentication authentication = new UsernamePasswordAuthenticationToken("yass@email.com",null, List.of(new SimpleGrantedAuthority("ROLE_"+"user")));
        SecurityContextHolder.getContext().setAuthentication(authentication);
        CreateTransactionRequest createTransactionRequest = new CreateTransactionRequest(receiver.getUsername(),BigDecimal.TWO,"test");
        UUID key = UUID.randomUUID();
        when(transactionRepository.findByIdempotencyKey(key)).thenReturn(Optional.of(new Transaction()));
        assertThrows(DuplicateException.class, ()-> transactionService.makeTransaction(key,createTransactionRequest));

    }
    @Test
    void transactionSenderEqualReceiver()
    {
        User sender = new User();
        sender.setId(UUID.randomUUID());
        sender.setUsername("yass");
        sender.setEmail("yass@email.com");
        sender.setPassword("yass123456");
        sender.setNumber("0623345678");
        sender.setAdresse("casaaaaaablaancaa");

        Wallet walletSender = new Wallet();
        walletSender.setAmount(BigDecimal.TEN);

        sender.setWallet(walletSender);
        Authentication authentication = new UsernamePasswordAuthenticationToken("yass@email.com",null, List.of(new SimpleGrantedAuthority("ROLE_"+"user")));
        SecurityContextHolder.getContext().setAuthentication(authentication);
        CreateTransactionRequest createTransactionRequest = new CreateTransactionRequest(sender.getUsername(),BigDecimal.TWO,"test");
        UUID key = UUID.randomUUID();
        when(transactionRepository.findByIdempotencyKey(key)).thenReturn(Optional.empty());
        when(userRepository.findByEmail(sender.getEmail())).thenReturn(Optional.of(sender));
        when(userRepository.findByUsername(sender.getUsername())).thenReturn(Optional.of(sender));

        assertThrows(TransactionException.class,()->transactionService.makeTransaction(key,createTransactionRequest));


    }
    @Test
    void transactionNotEnoughAmount()
    {
        User sender = new User();
        sender.setId(UUID.randomUUID());
        sender.setUsername("yass");
        sender.setEmail("yass@email.com");
        sender.setPassword("yass123456");
        sender.setNumber("0623345678");
        sender.setAdresse("casaaaaaablaancaa");
        User receiver = new User();
        receiver.setId(UUID.randomUUID());
        receiver.setUsername("yasso");
        receiver.setEmail("yasso@email.com");
        receiver.setPassword("yass123456");
        receiver.setNumber("0623345677");
        receiver.setAdresse("casaaaaaablaancaa");
        Wallet walletSender = new Wallet();
        walletSender.setId(UUID.randomUUID());
        walletSender.setAmount(BigDecimal.ZERO);

        Wallet walletReceiver= new Wallet();
        walletReceiver.setId(UUID.randomUUID());
        walletReceiver.setAmount(BigDecimal.TEN);
        sender.setWallet(walletSender);
        receiver.setWallet(walletReceiver);
        Authentication authentication = new UsernamePasswordAuthenticationToken("yass@email.com",null, List.of(new SimpleGrantedAuthority("ROLE_"+"user")));
        SecurityContextHolder.getContext().setAuthentication(authentication);
        CreateTransactionRequest createTransactionRequest = new CreateTransactionRequest(receiver.getUsername(),BigDecimal.TWO,"test");
        UUID key = UUID.randomUUID();
        when(transactionRepository.findByIdempotencyKey(key)).thenReturn(Optional.empty());
        when(userRepository.findByEmail(sender.getEmail())).thenReturn(Optional.of(sender));
        when(userRepository.findByUsername(receiver.getUsername())).thenReturn(Optional.of(receiver));
        when(walletRepository.findByIdForUpdate(sender.getWallet().getId())).thenReturn(Optional.of(walletSender));
        when(walletRepository.findByIdForUpdate(receiver.getWallet().getId())).thenReturn(Optional.of(walletReceiver));

        assertThrows(TransactionException.class,()->transactionService.makeTransaction(key,createTransactionRequest));


    }
}
// idempotency error - success - amount errors

//Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
//Optional<Transaction> checkTransaction = transactionRepository.findByIdempotencyKey(key);
//        if(checkTransaction.isPresent())
//        {
//        throw  new DuplicateException("Transaction already made");
//        }
//User user = userRepository.findByEmail(authentication.getName()).orElseThrow(()->new NotFoundException("user not found"));
//User receiver =  userRepository.findByUsername(createTransactionRequest.getReceiver()).orElseThrow(()->new NotFoundException("user not found"));
//        if(user.getId() == receiver.getId())
//        {
//        throw new TransactionException("you can't send to yourself");
//        }
//Wallet myWallet= walletRepository.findByIdForUpdate(user.getWallet().getId()).orElseThrow(()-> new NotFoundException("wallet not found"));
//Wallet receiverWallet= walletRepository.findByIdForUpdate(receiver.getWallet().getId()).orElseThrow(()-> new NotFoundException("wallet not found"));
//        if(myWallet.getAmount().compareTo(createTransactionRequest.getAmount()) == -1)
//        {
//        throw new TransactionException("you don't have enough amount");
//        }
//                myWallet.setAmount(myWallet.getAmount().subtract(createTransactionRequest.getAmount()));
//        walletRepository.save(myWallet);
//        receiverWallet.setAmount(receiverWallet.getAmount().add(createTransactionRequest.getAmount()));
//        walletRepository.save(receiverWallet);
//Transaction transaction = new Transaction();
//        transaction.setSender(user);
//        transaction.setReceiver(receiver);
//        transaction.setIdempotencyKey(key);
//        transaction.setAmount(createTransactionRequest.getAmount());
//        transaction.setDescription(createTransactionRequest.getDescription());
//        return transactionRepository.save(transaction);