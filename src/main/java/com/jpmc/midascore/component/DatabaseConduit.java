package com.jpmc.midascore.component;

import com.jpmc.midascore.entity.TransactionRecord;
import com.jpmc.midascore.entity.UserRecord;
import com.jpmc.midascore.foundation.Incentive;
import com.jpmc.midascore.foundation.Transaction;
import com.jpmc.midascore.repository.TransactionRepository;
import com.jpmc.midascore.repository.UserRepository;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component
public class DatabaseConduit {
    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;
    private final IncentiveService incentiveService;
    static final Logger logger = LoggerFactory.getLogger(DatabaseConduit.class);

    public DatabaseConduit(UserRepository userRepository,
                           TransactionRepository transactionRepository,
                           IncentiveService incentiveService) {
        this.userRepository = userRepository;
        this.transactionRepository = transactionRepository;
        this.incentiveService = incentiveService;
    }

    public void save(UserRecord userRecord) {
        userRepository.save(userRecord);
    }

    @KafkaListener(topics = "${general.kafka-topic}", groupId = "midas-group")
    public void processTransaction(Transaction transaction) {
        // 1. find sender and recipient
        UserRecord sender = userRepository.findById(transaction.getSenderId());
        UserRecord recipient = userRepository.findById(transaction.getRecipientId());

        // 2. validate
        if (sender == null || recipient == null) return;
        if (sender.getBalance() < transaction.getAmount()) return;

        // 3. get incentive from API
        Incentive incentive = incentiveService.getIncentive(transaction);
        float incentiveAmount = incentive != null ? incentive.getAmount() : 0;

        // 4. update balances
        // sender pays normal amount only
        sender.setBalance(sender.getBalance() - transaction.getAmount());
        // recipient gets normal amount + bonus incentive
        recipient.setBalance(recipient.getBalance() + transaction.getAmount() + incentiveAmount);

        // 5. save users
        userRepository.save(sender);
        userRepository.save(recipient);

        // 6. save transaction record
        TransactionRecord record = new TransactionRecord(
            transaction.getSenderId(),
            transaction.getRecipientId(),
            transaction.getAmount(),
            incentiveAmount
       );
        transactionRepository.save(record);

        // 7. log balances
        logger.info("Updated sender {} balance: {}", sender.getName(), sender.getBalance());
        logger.info("Updated recipient {} balance: {}", recipient.getName(), recipient.getBalance());
    }
}