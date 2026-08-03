package com.hotelpms.service.impl;

import com.hotelpms.dto.PaymentRequest;
import com.hotelpms.entity.Invoice;
import com.hotelpms.entity.InvoiceStatus;
import com.hotelpms.entity.Payment;
import com.hotelpms.exception.BadRequestException;
import com.hotelpms.exception.ResourceNotFoundException;
import com.hotelpms.repository.InvoiceRepository;
import com.hotelpms.repository.PaymentRepository;
import com.hotelpms.service.BillingService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class BillingServiceImpl implements BillingService {

    private final InvoiceRepository invoiceRepository;
    private final PaymentRepository paymentRepository;

    @Override
    @Transactional(readOnly = true)
    public Invoice getInvoiceById(Long id) {
        return invoiceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Invoice not found with id: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public Invoice getInvoiceByReservation(Long reservationId) {
        return invoiceRepository.findByReservationId(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Invoice not found for reservation id: " + reservationId));
    }

    @Override
    public Invoice addAdditionalCharge(Long invoiceId, BigDecimal amount, String reason) {
        Invoice invoice = getInvoiceById(invoiceId);
        if (invoice.getStatus() == InvoiceStatus.PAID) {
            throw new BadRequestException("Cannot add charges to a fully paid invoice");
        }
        invoice.setAdditionalCharges(invoice.getAdditionalCharges().add(amount));
        invoice.setTotalAmount(invoice.getRoomCharges().add(invoice.getTaxes()).add(invoice.getAdditionalCharges()));
        recalculateStatus(invoice);
        return invoiceRepository.save(invoice);
    }

    @Override
    public Invoice recordPayment(Long invoiceId, PaymentRequest request) {
        Invoice invoice = getInvoiceById(invoiceId);
        if (invoice.getStatus() == InvoiceStatus.PAID) {
            throw new BadRequestException("Invoice is already fully paid");
        }

        BigDecimal remaining = invoice.getTotalAmount().subtract(invoice.getAmountPaid());
        if (request.getAmount().compareTo(remaining) > 0) {
            throw new BadRequestException("Payment amount exceeds remaining balance of " + remaining);
        }

        Payment payment = Payment.builder()
                .invoice(invoice)
                .amount(request.getAmount())
                .paymentMethod(request.getPaymentMethod())
                .build();
        paymentRepository.save(payment);

        invoice.setAmountPaid(invoice.getAmountPaid().add(request.getAmount()));
        recalculateStatus(invoice);

        return invoiceRepository.save(invoice);
    }

    private void recalculateStatus(Invoice invoice) {
        if (invoice.getAmountPaid().compareTo(invoice.getTotalAmount()) >= 0) {
            invoice.setStatus(InvoiceStatus.PAID);
        } else if (invoice.getAmountPaid().compareTo(BigDecimal.ZERO) > 0) {
            invoice.setStatus(InvoiceStatus.PARTIALLY_PAID);
        } else {
            invoice.setStatus(InvoiceStatus.PENDING);
        }
    }
}
