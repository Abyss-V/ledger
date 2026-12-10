package com.ledgerflow.backend.security;

import com.ledgerflow.backend.user.UserRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Service;

@Service
public class UserDetailsServiceImp implements UserDetailsService {
    private final UserRepository userRepository;


    public UserDetailsServiceImp(UserRepository userRepository) {
        this.userRepository = userRepository;
    }
    @Override
    public UserDetails loadUserByUsername(String email)
    {
        com.ledgerflow.backend.user.User user = userRepository.findByEmail(email).orElseThrow(RuntimeException::new);
        return User.builder().username(user.getEmail()).password(user.getPassword()).roles(user.getRole().name()).build();
    }
}
