package com.ledgerflow.backend.transaction;

import com.ledgerflow.backend.exception.NotFoundException;
import jakarta.persistence.Table;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import javax.swing.text.html.Option;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RestController
@CrossOrigin
@RequestMapping("/api")
public class TransactionController {


    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @GetMapping("/transaction")
    public List<TransactionResponse> transactions()
    {
        List<Transaction> transactions = transactionService.transactions();
        return transactions.stream().map(transaction ->new TransactionResponse(transaction.getId(),transaction.getSender().getUsername(),transaction.getReceiver().getUsername(),transaction.getAmount(),transaction.getDescription(),transaction.getCreatedAt())).toList();
    }
    @GetMapping("/transaction/{id}")
    public TransactionResponse transaction(@PathVariable UUID id)
    {
        Transaction transaction = transactionService.transaction(id).orElseThrow(()->new NotFoundException("no transaction found"));

        return new TransactionResponse(transaction.getId(),transaction.getSender().getUsername(),transaction.getReceiver().getUsername(),transaction.getAmount(),transaction.getDescription(),transaction.getCreatedAt());
    }
    @PutMapping("/transaction")
    public TransactionResponse makeTransaction(@RequestHeader("Idempotency-Key")UUID key,@Valid @RequestBody CreateTransactionRequest createTransactionRequest)
    {
        Transaction  transaction = transactionService.makeTransaction(key,createTransactionRequest);
        return new TransactionResponse(transaction.getId(),transaction.getSender().getUsername(),transaction.getReceiver().getUsername(),transaction.getAmount(),transaction.getDescription(),transaction.getCreatedAt());
    }
}
