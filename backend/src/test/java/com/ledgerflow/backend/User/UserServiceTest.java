package com.ledgerflow.backend.User;

import com.ledgerflow.backend.exception.DeletionRejectException;
import com.ledgerflow.backend.exception.NotFoundException;
import com.ledgerflow.backend.user.EditUserRequest;
import com.ledgerflow.backend.user.User;
import com.ledgerflow.backend.user.UserRepository;
import com.ledgerflow.backend.user.UserService;
import com.ledgerflow.backend.wallet.Wallet;
import com.ledgerflow.backend.wallet.WalletRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {
    @Mock
    UserRepository userRepository;
    @Mock
    WalletRepository walletRepository;
    @Mock
    PasswordEncoder passwordEncoder;
    @InjectMocks
    UserService userService;
    @AfterEach
    void clearContext(){SecurityContextHolder.clearContext();}
    @Test
    void updateProfileSuccess()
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
        when(passwordEncoder.encode("password12345")).thenReturn("hashed");
        when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.of(user));
        EditUserRequest editUserRequest = new EditUserRequest("test1234","email@email.com","adresse1234","0612345679","password12345");
        when(userRepository.save(user)).thenReturn(user);
        User userResponse = userService.updateProfile(editUserRequest);
        assertEquals(userResponse.getEmail(),"email@email.com");
    }
    @Test
    void updateProfileNotFound()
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
        when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.empty());
        EditUserRequest editUserRequest = new EditUserRequest("test1234","email@email.com","adresse1234","0612345679","password12345");

        assertThrows(NotFoundException.class,()-> userService.updateProfile(editUserRequest));
    }
    @Test
    void deleteUser()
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
        when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.of(user));

        assertDoesNotThrow(()->userService.deleteProfile());
    }
    @Test
    void deleteUserThrowDataError()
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
        when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.of(user));
        doThrow(new DataIntegrityViolationException("fk constraint")).when(userRepository).delete(user);
        assertThrows(DeletionRejectException.class,()->userService.deleteProfile());
    }
}
//public User updateProfile(EditUserRequest editUserRequest)
//{
//    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
//    User user = userRepository.findByEmail(authentication.getName()).orElseThrow(()->new NotFoundException("user not found"));
//    if(editUserRequest.getUsername() != null && !editUserRequest.getUsername().replace(" ","").isEmpty())
//    {
//        user.setUsername(editUserRequest.getUsername());
//    }
//
//    if(editUserRequest.getPassword() != null && !editUserRequest.getPassword().replace(" ","").isEmpty())
//    {
//        String hashedPassword = passwordEncoder.encode(editUserRequest.getPassword());
//        user.setPassword(hashedPassword);
//    }
//    if(editUserRequest.getEmail()!=null && !editUserRequest.getEmail().replace(" ","").isEmpty())
//    {
//        user.setEmail(editUserRequest.getEmail());
//    }
//    if(editUserRequest.getAdresse()!=null && !editUserRequest.getAdresse().replace(" ","").isEmpty())
//    {
//        user.setAdresse(editUserRequest.getAdresse());
//    }
//    if(editUserRequest.getNumber()!=null && !editUserRequest.getNumber().replace(" ","").isEmpty())
//    {
//        user.setNumber(editUserRequest.getNumber());
//    }
//    return userRepository.save(user);
//
//}
//public void deleteProfile()
//{
//    try {
//        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
//        User user = userRepository.findByEmail(authentication.getName()).orElseThrow(() -> new NotFoundException("user not found"));
//        userRepository.delete(user);
//        walletRepository.delete(user.getWallet());
//    }
//    catch(DataAccessException e)
//    {
//        throw new DeletionRejectException(e.getMessage());
//    }
//}