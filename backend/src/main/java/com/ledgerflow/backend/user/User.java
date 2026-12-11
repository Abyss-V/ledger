package com.ledgerflow.backend.user;

import com.ledgerflow.backend.wallet.Wallet;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;
@Entity(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @Column(nullable = false,unique = true,length = 255)
    private String username;
    @Column(nullable = false,unique = true,length = 255)
    private String email;
    @Column(nullable = false)
    private String adresse;
    @Column(nullable = false,unique = true)
    private String number;
    @Column(nullable = false,length = 255)
    @Enumerated(EnumType.STRING)
    private Role role;
    @Column(nullable = false,length = 255)
    private String password;
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "wallet_id")
    private Wallet wallet;
    private Instant createdAt = Instant.now();


    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }


    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getAdresse() {
        return adresse;
    }

    public void setAdresse(String adresse) {
        this.adresse = adresse;
    }

    public String getNumber() {
        return number;
    }

    public void setNumber(String number) {
        this.number = number;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Wallet getWallet() {
        return wallet;
    }

    public void setWallet(Wallet wallet) {
        this.wallet = wallet;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

}
