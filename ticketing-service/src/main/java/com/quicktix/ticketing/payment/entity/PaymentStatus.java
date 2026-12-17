package com.quicktix.ticketing.payment.entity;

/**
 * Payment status enumeration
 */
public enum PaymentStatus {
    PENDING,
    PROCESSING,
    SUCCESS,
    FAILED,
    REFUNDED,
    EXPIRED
}
