package com.bhm.model;

public record PaymentRecord(int id, int invoiceId, long amount, String paymentDate,
                            String note, String source, String createdAt) {}
