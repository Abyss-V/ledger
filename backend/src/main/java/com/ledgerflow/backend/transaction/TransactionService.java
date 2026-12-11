package com.ledgerflow.backend.transaction;

import com.ledgerflow.backend.exception.DuplicateException;
import com.ledgerflow.backend.exception.NotFoundException;
import com.ledgerflow.backend.exception.TransactionException;
import com.ledgerflow.backend.user.User;
import com.ledgerflow.backend.user.UserRepository;
import com.ledgerflow.backend.wallet.Wallet;
import com.ledgerflow.backend.wallet.WalletRepository;
import jakarta.transaction.Transactional;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class TransactionService {
    private final WalletRepository walletRepository;
    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;
    public TransactionService(WalletRepository walletRepository, TransactionRepository transactionRepository, UserRepository userRepository) {
        this.walletRepository = walletRepository;
        this.transactionRepository = transactionRepository;
        this.userRepository = userRepository;
    }
    public List<Transaction> transactions()
    {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User user = userRepository.findByEmail(authentication.getName()).orElseThrow(()->new NotFoundException("user not found"));
        List <Transaction> receiver = transactionRepository.findByReceiver(user);
        List <Transaction> sender = transactionRepository.findBySender(user);
        List<Transaction> merged = new ArrayList<>(receiver);
        merged.addAll(sender);
        return merged;
    }
    public Optional<Transaction> transaction(UUID id)
    {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User user = userRepository.findByEmail(authentication.getName()).orElseThrow(()->new NotFoundException("user not found"));
        Optional<Transaction> t1 = transactionRepository.findByIdAndSender(id,user);

        Optional<Transaction> t2 = transactionRepository.findByIdAndReceiver(id,user);
        if(!t1.isPresent() && !t2.isPresent())
        {
            throw new NotFoundException("transaction not found");
        }
        if(t1.isPresent())
        {
            return t1;
        }
        return t2;
    }
    @Transactional
    public Transaction makeTransaction(UUID key,CreateTransactionRequest createTransactionRequest)
    {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User user = userRepository.findByEmail(authentication.getName()).orElseThrow(()->new NotFoundException("user not found"));
        User receiver =  userRepository.findByUsername(createTransactionRequest.getReceiver()).orElseThrow(()->new NotFoundException("user not found"));
        if(user.getId().equals(receiver.getId()))
        {
            throw new TransactionException("you can't send to yourself");
        }
        Wallet myWallet;
        Wallet receiverWallet;
        if (user.getId().compareTo(receiver.getId()) < 0) {
            myWallet = walletRepository.findByIdForUpdate(user.getWallet().getId()).orElseThrow(() -> new NotFoundException("wallet not found"));
            receiverWallet = walletRepository.findByIdForUpdate(receiver.getWallet().getId()).orElseThrow(() -> new NotFoundException("wallet not found"));
            Optional<Transaction> checkTransaction = transactionRepository.findBySenderAndIdempotencyKey(user,key);
            if(checkTransaction.isPresent())
            {
                throw  new DuplicateException("Transaction already made");
            }

        }
        else
        {
            receiverWallet = walletRepository.findByIdForUpdate(receiver.getWallet().getId()).orElseThrow(() -> new NotFoundException("wallet not found"));
            myWallet = walletRepository.findByIdForUpdate(user.getWallet().getId()).orElseThrow(() -> new NotFoundException("wallet not found"));
            Optional<Transaction> checkTransaction = transactionRepository.findBySenderAndIdempotencyKey(user,key);
            if(checkTransaction.isPresent())
            {
                throw  new DuplicateException("Transaction already made");
            }


        }
        if (myWallet.getAmount().compareTo(createTransactionRequest.getAmount()) < 0) {
            throw new TransactionException("you don't have enough amount");
        }
        myWallet.setAmount(myWallet.getAmount().subtract(createTransactionRequest.getAmount()));
        walletRepository.save(myWallet);
        receiverWallet.setAmount(receiverWallet.getAmount().add(createTransactionRequest.getAmount()));
        walletRepository.save(receiverWallet);
        Transaction transaction = new Transaction();
        transaction.setSender(user);
        transaction.setReceiver(receiver);
        transaction.setIdempotencyKey(key);
        transaction.setAmount(createTransactionRequest.getAmount());
        transaction.setDescription(createTransactionRequest.getDescription());
        return transactionRepository.save(transaction);
    }

}
