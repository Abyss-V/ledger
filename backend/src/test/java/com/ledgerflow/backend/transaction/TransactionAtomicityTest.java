package com.ledgerflow.backend.transaction;

import com.ledgerflow.backend.TestContainersConfig;
import com.ledgerflow.backend.exception.NotFoundException;
import com.ledgerflow.backend.user.Role;
import com.ledgerflow.backend.user.User;
import com.ledgerflow.backend.user.UserRepository;
import com.ledgerflow.backend.wallet.Wallet;
import com.ledgerflow.backend.wallet.WalletRepository;
import com.ledgerflow.backend.wallet.WalletService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
@SpringBootTest
@Import(TestContainersConfig.class)
public class TransactionAtomicityTest {
    @Autowired
    private JdbcTemplate jdbcTemplate;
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
    @Test
    void shouldRollbackTransferOnPersistenceFailure()
    {
        User sender = createUser("100.00");
        User receiver = createUser("10.00");
        UUID key = UUID.randomUUID();
        jdbcTemplate.execute("ALTER TABLE transactions ADD CONSTRAINT test_reject_key "+"CHECK (idempotency_key <> '" + key + "'::uuid)");
        try
        {
            authentication(sender);
            assertThrows(DataIntegrityViolationException.class,()->
            {
                transactionService.makeTransaction(
                        key,
                        new CreateTransactionRequest(
                                receiver.getUsername(),
                                new BigDecimal("30.00"),
                                "Atomicity test"
                        ));
            });
            assertBalance(sender,"100.00");
            assertBalance(receiver,"10.00");
            assertEquals(0,transactionRepository.findBySender(sender).size());
        }
        finally {
            SecurityContextHolder.clearContext();
            jdbcTemplate.execute("ALTER TABLE transactions DROP CONSTRAINT test_reject_key");
        }
    }

}
