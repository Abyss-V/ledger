package com.ledgerflow.backend.user;

import com.ledgerflow.backend.wallet.Wallet;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.UUID;

public class EditUserRequest {
        @Size(min = 3, max = 50)
        private String username;
        @Email(message = "Invalid email address")
        private String email;
        @Size(min = 10, max = 100)
        private String adresse;
        @Size(min = 10, max = 10)
        private String number;
        @Size(min = 8, message = "Password must contain at least 8 characters")
        private String password;

    public EditUserRequest(String username, String email, String adresse, String number, String password) {
        this.username = username;
        this.email = email;
        this.adresse = adresse;
        this.number = number;
        this.password = password;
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




        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }



    }


