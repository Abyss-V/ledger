package com.ledgerflow.backend.user;

import com.ledgerflow.backend.exception.DeletionRejectException;
import com.ledgerflow.backend.exception.NotFoundException;
import com.ledgerflow.backend.wallet.WalletRepository;
import jakarta.transaction.Transactional;
import org.springframework.dao.DataAccessException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final WalletRepository walletRepository;
    private PasswordEncoder passwordEncoder;
    public UserService(UserRepository userRepository, WalletRepository walletRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.walletRepository = walletRepository;
        this.passwordEncoder = passwordEncoder;
    }
    public User profile()
    {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User user = userRepository.findByEmail(authentication.getName()).orElseThrow(()->new NotFoundException("user not found"));
        return user;
    }
    public User updateProfile(EditUserRequest editUserRequest)
    {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User user = userRepository.findByEmail(authentication.getName()).orElseThrow(()->new NotFoundException("user not found"));
        if(editUserRequest.getUsername() != null && !editUserRequest.getUsername().replace(" ","").isEmpty())
        {
            user.setUsername(editUserRequest.getUsername());
        }

        if(editUserRequest.getPassword() != null && !editUserRequest.getPassword().replace(" ","").isEmpty())
        {
            String hashedPassword = passwordEncoder.encode(editUserRequest.getPassword());
            user.setPassword(hashedPassword);
        }
        if(editUserRequest.getEmail()!=null && !editUserRequest.getEmail().replace(" ","").isEmpty())
        {
            user.setEmail(editUserRequest.getEmail());
        }
        if(editUserRequest.getAdresse()!=null && !editUserRequest.getAdresse().replace(" ","").isEmpty())
        {
            user.setAdresse(editUserRequest.getAdresse());
        }
        if(editUserRequest.getNumber()!=null && !editUserRequest.getNumber().replace(" ","").isEmpty())
        {
            user.setNumber(editUserRequest.getNumber());
        }
        return userRepository.save(user);

    }
    @Transactional
    public void deleteProfile()
    {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            User user = userRepository.findByEmail(authentication.getName()).orElseThrow(() -> new NotFoundException("user not found"));
            userRepository.delete(user);
            walletRepository.delete(user.getWallet());
        }
        catch(DataAccessException e)
        {
            throw new DeletionRejectException(e.getMessage());
        }
    }
}
