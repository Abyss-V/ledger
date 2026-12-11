package com.ledgerflow.backend.wallet;

import com.ledgerflow.backend.exception.FundingException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.UUID;

@RestController
@CrossOrigin
@RequestMapping("/api")
public class WalletController {
    private final WalletService walletService;

    public WalletController(WalletService walletService) {
        this.walletService = walletService;
    }
    @GetMapping("/wallet")
    public WalletResponse wallet()
    {
        Wallet wallet = walletService.wallet();
        return new WalletResponse(wallet.getWalletCardNumber(),wallet.getAmount(),wallet.getCreatedAt());
    }
    @PostMapping("/wallet/fund")
    public ResponseEntity fund(@RequestHeader("idempotency-key") UUID key, @RequestBody BigDecimal amount)
    {
        walletService.fund(key,amount);

        return ResponseEntity.status(200).build();
    }
}
