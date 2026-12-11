package com.ledgerflow.backend.transaction;

import com.ledgerflow.backend.TestContainersConfig;

import com.ledgerflow.backend.exception.FundingException;
import com.ledgerflow.backend.exception.NotFoundException;
import com.ledgerflow.backend.exception.TransactionException;
import com.ledgerflow.backend.user.Role;
import com.ledgerflow.backend.user.User;
import com.ledgerflow.backend.user.UserRepository;
import com.ledgerflow.backend.wallet.Wallet;
import com.ledgerflow.backend.wallet.WalletRepository;
import com.ledgerflow.backend.wallet.WalletService;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Import(TestContainersConfig.class)
public class TransactionConcurrencyTest {
    @Autowired
    private TransactionService transactionService;
    @Autowired
    private WalletRepository walletRepository;
    @Autowired
    private WalletService walletService;
    @Autowired
    private TransactionRepository transactionRepository;
    @Autowired
    private UserRepository userRepository;
    private User createUser(String amount)
    {
        Wallet wallet = new Wallet();
        wallet.setAmount(new BigDecimal(amount));
        walletRepository.saveAndFlush(wallet);
        UUID unique = UUID.randomUUID();
        User user = new User();
        user.setUsername("yass"+unique);
        user.setEmail("yass"+unique+"@email.com");
        user.setPassword("yass123456");
        user.setNumber(unique.toString());
        user.setRole(Role.user);
        user.setAdresse("casaaaaaablaancaa");
        user.setWallet(wallet);
        return userRepository.saveAndFlush(user);
    }
    private void authentication(User user)
    {
        Authentication authentication = new UsernamePasswordAuthenticationToken(user.getEmail(),null, List.of(new SimpleGrantedAuthority("ROLE_"+"user")));
        SecurityContextHolder.getContext().setAuthentication(authentication);
    }
    private BigDecimal getBalance(User user)
    {
        return walletRepository.findById(user.getWallet().getId()).orElseThrow(()->new NotFoundException("wallet not found")).getAmount();
    }
    private void assertBalance(User user,String expected)
    {
        assertEquals(0,getBalance(user).compareTo(new BigDecimal(expected)));
    }
    private List<Boolean> runConcurrently(Callable<Boolean> task1,Callable<Boolean> task2)throws Exception{
        ExecutorService executer = Executors.newFixedThreadPool(2);
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);
        try
        {
            Future<Boolean> first = executer.submit(()->
            {
                ready.countDown();
                if(!start.await(10,TimeUnit.SECONDS))
                {
                    throw new IllegalStateException("start timeout");
                }
                return task1.call();
            });
            Future<Boolean> second = executer.submit(()->
            {
                ready.countDown();
                if(!start.await(10,TimeUnit.SECONDS))
                {
                    throw new IllegalStateException("start timeout");
                }
                return task2.call();
            });

            assertTrue(ready.await(10,TimeUnit.SECONDS));
            start.countDown();
            return List.of(first.get(15,TimeUnit.SECONDS),second.get(15,TimeUnit.SECONDS));
        }finally {
            start.countDown();
            executer.shutdownNow();
            assertTrue(executer.awaitTermination(15,TimeUnit.SECONDS));
        }

    }
    private boolean transfer(User sender, User receiver,String amount) throws InterruptedException {
        try {
            authentication(sender);

            transactionService.makeTransaction(UUID.randomUUID(),new CreateTransactionRequest(receiver.getUsername(),new BigDecimal(amount),"Concurrent transfer"));
            return true;
        } catch (TransactionException e) {
            assertEquals("you don't have enough amount", e.getMessage());
            return false;
        }finally {
            SecurityContextHolder.clearContext();
        }
    }
    @Test
    void shouldPreventDoubleSpending() throws Exception
    {
        User sender = createUser("100.00");
        User receiverA = createUser("10.00");
        User receiverB = createUser("10.00");
        List<Boolean> results = runConcurrently(()->transfer(sender,receiverA,"80.00"),()->transfer(sender,receiverB,"80.00"));
        Boolean result1 = results.get(0);
        Boolean result2 = results.get(1);

        assertNotEquals(result1,result2);
        assertBalance(sender,"20.00");
        assertBalance(receiverA,result1?"90.00":"10.00");
        assertBalance(receiverB,result2?"90.00":"10.00");
        assertEquals(1,transactionRepository.findBySender(sender).size());


    }
    @Test
    void shouldPreventLostDebitUpdates()throws Exception
    {
        User sender = createUser("160.00");
        User receiverA = createUser("10.00");
        User receiverB = createUser("10.00");
        List<Boolean> results = runConcurrently(()->transfer(sender,receiverA,"80.00"),()->transfer(sender,receiverB,"80.00"));
        Boolean result1 = results.get(0);
        Boolean result2 = results.get(1);

        assertEquals(result1,result2);
        assertBalance(sender,"0.00");
        assertBalance(receiverA,"90.00");
        assertBalance(receiverB,"90.00");
        assertEquals(2,transactionRepository.findBySender(sender).size());
    }
    @Test
    void shouldApplyBothConcurrentCredits()throws Exception
    {
        User senderA = createUser("100.00");
        User senderB = createUser("100.00");
        User receiver = createUser("10.00");
        List<Boolean> results = runConcurrently(()->transfer(senderA,receiver,"30.00"),()->transfer(senderB,receiver,"40.00"));
        Boolean result1 = results.get(0);
        Boolean result2 = results.get(1);

        assertEquals(result1,result2);
        assertBalance(senderA,"70.00");
        assertBalance(senderB,"60.00");

        assertBalance(receiver,"80.00");
        assertEquals(2,transactionRepository.findByReceiver(receiver).size());
    }
    @Test
    void shouldCompleteOpposingTransfersWithoutDeadlock() throws Exception
    {
        User senderA = createUser("100.00");
        User senderB = createUser("100.00");
        List<Boolean> results = runConcurrently(()->transfer(senderA,senderB,"30.00"),()->transfer(senderB,senderA,"40.00"));
        Boolean result1 = results.get(0);
        Boolean result2 = results.get(1);

        assertTrue(result1);
        assertTrue(result2);

        assertBalance(senderA, "110.00");
        assertBalance(senderB, "90.00");
        assertEquals(1,transactionRepository.findByReceiver(senderA).size());
        assertEquals(1,transactionRepository.findByReceiver(senderB).size());
    }
    Boolean fund(User user,String amount)
    {
        try
        {
        authentication(user);
        walletService.fund(UUID.randomUUID(),new BigDecimal(amount));
        return true;
        } catch (FundingException e) {
            assertEquals("something wrong", e.getMessage());
            return false;
        }finally {
            SecurityContextHolder.clearContext();
        }
    }
    @Test
    void shouldApplyConcurrentFundingAndTransfer()throws Exception
    {
        User sender = createUser("100.00");
        User receiver = createUser("100.00");
        List<Boolean> results = runConcurrently(()->fund(sender,"50.00"),()->transfer(sender,receiver,"30.00"));
        Boolean result1 = results.get(0);
        Boolean result2 = results.get(1);

        assertTrue(result1);
        assertTrue(result2);
        assertBalance(sender, "120.00");
        assertBalance(receiver, "130.00");

        assertEquals(1, transactionRepository.findBySender(sender).size());
        assertEquals(1, transactionRepository.findByReceiver(receiver).size());

    }
}
