package com.hotelpms.controller;

import com.hotelpms.dto.AdditionalChargeRequest;
import com.hotelpms.dto.PaymentRequest;
import com.hotelpms.entity.Invoice;
import com.hotelpms.service.BillingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequestMapping("/api/invoices")
@RequiredArgsConstructor
public class BillingController {

    private final BillingService billingService;

    @GetMapping("/{id}")
    public ResponseEntity<Invoice> getInvoice(@PathVariable Long id) {
        return ResponseEntity.ok(billingService.getInvoiceById(id));
    }

    @GetMapping("/reservation/{reservationId}")
    public ResponseEntity<Invoice> getInvoiceByReservation(@PathVariable Long reservationId) {
        return ResponseEntity.ok(billingService.getInvoiceByReservation(reservationId));
    }

    @PostMapping("/{id}/charges")
    public ResponseEntity<Invoice> addCharge(@PathVariable Long id, @Valid @RequestBody AdditionalChargeRequest request) {
        return ResponseEntity.ok(billingService.addAdditionalCharge(id, request.getAmount(), request.getReason()));
    }

    @PostMapping("/{id}/payments")
    public ResponseEntity<Invoice> recordPayment(@PathVariable Long id, @Valid @RequestBody PaymentRequest request) {
        return ResponseEntity.ok(billingService.recordPayment(id, request));
    }
}
