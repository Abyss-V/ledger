package com.ledgerflow.backend.transaction;

import com.ledgerflow.backend.TestContainersConfig;
import com.ledgerflow.backend.exception.DuplicateException;
import com.ledgerflow.backend.exception.NotFoundException;
import com.ledgerflow.backend.exception.TransactionException;
import com.ledgerflow.backend.user.Role;
import com.ledgerflow.backend.user.User;
import com.ledgerflow.backend.user.UserRepository;
import com.ledgerflow.backend.wallet.FundingHistoryRepository;
import com.ledgerflow.backend.wallet.Wallet;
import com.ledgerflow.backend.wallet.WalletRepository;
import com.ledgerflow.backend.wallet.WalletService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Import(TestContainersConfig.class)
public class TransactionIdempotencyTest {
    @Autowired
    private TransactionService transactionService;
    @Autowired
    private WalletRepository walletRepository;
    @Autowired
    private WalletService walletService;
    @Autowired
    private FundingHistoryRepository fundingHistoryRepository;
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
    private List<Boolean> runConcurrently(Callable<Boolean> task1, Callable<Boolean> task2)throws Exception{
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

    @Test
    void shouldPreventDuplicateSequentialTransfers() throws  Exception
    {
        UUID key = UUID.randomUUID();
        User sender = createUser("100.00");
        User receiver = createUser("10.00");
        authentication(sender);
        assertThrows(DuplicateException.class,()->{
            transactionService.makeTransaction(key,new CreateTransactionRequest(receiver.getUsername(),new BigDecimal("10.00"),"Idempotency transfer"));
            transactionService.makeTransaction(key,new CreateTransactionRequest(receiver.getUsername(),new BigDecimal("10.00"),"Idempotency transfer"));


        });


        assertEquals(1,transactionRepository.findBySender(sender).size());
    }
    private boolean transfer(User sender, User receiver,
                             String amount, UUID key) {
        try {
            authentication(sender);

            transactionService.makeTransaction(
                    key,
                    new CreateTransactionRequest(
                            receiver.getUsername(),
                            new BigDecimal(amount),
                            "Idempotency test"
                    )
            );

            return true;
        } catch (DuplicateException e) {
            return false;
        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    @Test
    void shouldPreventDuplicateSequentialFunding() throws  Exception
    {
        UUID key = UUID.randomUUID();
        User sender = createUser("100.00");

        authentication(sender);
        assertThrows(DuplicateException.class,()->{
         walletService.fund(key,new BigDecimal("50.00"));
         walletService.fund(key,new BigDecimal("50.00"));

        });


        assertEquals(1,fundingHistoryRepository.findByUser(sender).size());
    }
    @Test
    void shouldPreventDuplicateConcurrentTransfers() throws Exception
    {
        UUID key = UUID.randomUUID();
        User sender = createUser("100.00");
        User receiver = createUser("10.00");

        List<Boolean> results = runConcurrently(()->transfer(sender,receiver,"30.00",key),()->transfer(sender,receiver,"30.00",key));
        Boolean result1 = results.get(0);
        Boolean result2 = results.get(1);

        assertNotEquals(result1,result2);
        assertBalance(sender,"70.00");
        assertBalance(receiver,"40.00");

        assertEquals(1,transactionRepository.findBySender(sender).size());

    }
    private boolean fund(User user, String amount, UUID key) {
        try {
            authentication(user);

            walletService.fund(key, new BigDecimal(amount));

            return true;
        } catch (DuplicateException e) {
            return false;
        } finally {
            SecurityContextHolder.clearContext();
        }
    }
    @Test
    void shouldPreventDuplicateConcurrentFunding() throws Exception {
        UUID key = UUID.randomUUID();
        User user = createUser("100.00");


        List<Boolean> results = runConcurrently(()->fund(user,"50.00",key),()->fund(user,"50.00",key));
        Boolean result1 = results.get(0);
        Boolean result2 = results.get(1);

        assertNotEquals(result1,result2);
        assertBalance(user,"150.00");

        assertEquals(1,fundingHistoryRepository.findByUser(user).size());
    }
}
