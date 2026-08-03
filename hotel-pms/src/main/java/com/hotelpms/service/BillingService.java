package com.hotelpms.service;

import com.hotelpms.dto.PaymentRequest;
import com.hotelpms.entity.Invoice;

import java.math.BigDecimal;

public interface BillingService {
    Invoice getInvoiceById(Long id);
    Invoice getInvoiceByReservation(Long reservationId);
    Invoice addAdditionalCharge(Long invoiceId, BigDecimal amount, String reason);
    Invoice recordPayment(Long invoiceId, PaymentRequest request);
}
