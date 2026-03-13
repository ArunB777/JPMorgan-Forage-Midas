package com.jpmc.midascore.entity;

import jakarta.persistence.*;

@Entity
public class TransactionRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private long id;

    private long senderId;
    private long recipientId;
    private float amount;
    private float incentiveAmount;

    public TransactionRecord() {}

    public TransactionRecord(long senderId, long recipientId, 
                              float amount, float incentiveAmount) {
        this.senderId = senderId;
        this.recipientId = recipientId;
        this.amount = amount;
        this.incentiveAmount = incentiveAmount;
    }

    public long getId() { return id; }
    public long getSenderId() { return senderId; }
    public long getRecipientId() { return recipientId; }
    public float getAmount() { return amount; }
    public float getIncentiveAmount() { return incentiveAmount; }
}