package org.example.payment.service;

import org.example.payment.dto.request.CreatePaymentDto;
import org.example.payment.dto.response.PaymentResponse;
import org.example.payment.event.PaymentReservedEvent;

import java.util.List;

public interface PaymentService {
    PaymentResponse createPayment(CreatePaymentDto dto);
    PaymentResponse getPaymentByReferenceId(String referenceId);
    List<PaymentResponse> getPaymentsByUserId(String userId);
    void handlePaymentReserved(PaymentReservedEvent event);
}
