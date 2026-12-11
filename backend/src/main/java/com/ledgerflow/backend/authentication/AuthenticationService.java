package com.ledgerflow.backend.authentication;

import com.ledgerflow.backend.exception.NotFoundException;
import com.ledgerflow.backend.exception.SignupException;
import com.ledgerflow.backend.user.Role;
import com.ledgerflow.backend.user.User;
import com.ledgerflow.backend.user.UserRepository;
import com.ledgerflow.backend.wallet.Wallet;
import com.ledgerflow.backend.wallet.WalletRepository;
import jakarta.transaction.Transactional;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class AuthenticationService {
    private final UserRepository userRepository;
    private PasswordEncoder passwordEncoder;
    private final WalletRepository walletRepository;
    private final AuthenticationManager authenticationManager;
    private final JwtEncoder jwtEncoder;

    public AuthenticationService(UserRepository userRepository, PasswordEncoder passwordEncoder, WalletRepository walletRepository, AuthenticationManager authenticationManager, JwtEncoder jwtEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.walletRepository = walletRepository;
        this.authenticationManager = authenticationManager;
        this.jwtEncoder = jwtEncoder;
    }

    public String login(LoginRequest loginRequest)
    {
        Authentication authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(loginRequest.getEmail(),loginRequest.getPassword()));
        UserDetails userPrincipal = (UserDetails) authentication.getPrincipal();
        userRepository.findByEmail(userPrincipal.getUsername()).orElseThrow(()->new NotFoundException("user not found"));
        Instant now = Instant.now();
        long expiry = 900L;
        String scope = authentication.getAuthorities().stream().map(GrantedAuthority::getAuthority).collect(Collectors.joining(" "));
        JwtClaimsSet claims = JwtClaimsSet.builder().issuer("self").issuedAt(now).expiresAt(now.plusSeconds(expiry)).subject(authentication.getName()).claim("scope",scope).build();
        return jwtEncoder.encode(JwtEncoderParameters.from(claims)).getTokenValue();

    }
    public User signup(SignupRequest signupRequest) {

            String email = signupRequest.getEmail();
            Optional<User> existingUser = userRepository.findByEmail(email);
            if (existingUser.isPresent()) {
                throw new SignupException("this Email already taken");
            }
            String hashedPassword = passwordEncoder.encode(signupRequest.getPassword());
            User user = new User();
            Wallet wallet = new Wallet();
            wallet.setAmount(BigDecimal.ZERO);

            walletRepository.save(wallet);
            user.setUsername(signupRequest.getUsername());
            user.setEmail(signupRequest.getEmail());
            user.setAdresse(signupRequest.getAdresse());
            user.setNumber(signupRequest.getNumber());
            user.setWallet(wallet);
            user.setPassword(hashedPassword);
            user.setRole(Role.user);
            return userRepository.save(user);





    }
}


