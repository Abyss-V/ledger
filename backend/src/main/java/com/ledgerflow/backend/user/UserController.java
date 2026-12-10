package com.ledgerflow.backend.user;

import com.ledgerflow.backend.exception.DeletionRejectException;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@CrossOrigin
@RequestMapping("/api")
public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }
    @GetMapping("/profile")
    public UserResponse profile()
    {
        User user = userService.profile();
        return new UserResponse(user.getUsername(),user.getEmail(),user.getRole(),user.getAdresse(),user.getNumber(),user.getWallet(),user.getCreatedAt());
    }
    @PutMapping("/profile")
    public UserResponse updateProfile(@Valid @RequestBody EditUserRequest editUserRequest)
    {
        User user = userService.updateProfile(editUserRequest);
        return new UserResponse(user.getUsername(),user.getEmail(),user.getRole(),user.getAdresse(),user.getNumber(),user.getWallet(),user.getCreatedAt());

    }
    @DeleteMapping("/profile")
    public ResponseEntity deleteProfile()
    {
        userService.deleteProfile();
        return  ResponseEntity.status(200).build();
    }
}
