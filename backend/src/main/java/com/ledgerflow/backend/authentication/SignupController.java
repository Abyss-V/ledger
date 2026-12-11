package com.ledgerflow.backend.authentication;


import com.ledgerflow.backend.exception.SignupException;
import com.ledgerflow.backend.user.Role;
import com.ledgerflow.backend.user.User;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@CrossOrigin
@RequestMapping("/api")
public class SignupController {
    private final AuthenticationService authenticationService;

    public SignupController(AuthenticationService authenticationService) {
        this.authenticationService = authenticationService;
    }
    @PostMapping("/signup")
    public AuthResponse signup(@Valid @RequestBody SignupRequest signupRequest)
    {
        User user = authenticationService.signup(signupRequest);
        return new AuthResponse(user.getUsername(),user.getEmail(), user.getRole());
    }
}
