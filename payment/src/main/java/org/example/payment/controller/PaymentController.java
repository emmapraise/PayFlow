package org.example.payment.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.payment.constants.MessageConstants;
import org.example.payment.dto.request.CreatePaymentDto;
import org.example.payment.dto.response.ApiResponse;
import org.example.payment.dto.response.PaymentResponse;
import org.example.payment.service.PaymentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/payments")
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping
    public ResponseEntity<ApiResponse<PaymentResponse>> createPayment(@Valid @RequestBody CreatePaymentDto dto) {
        PaymentResponse response = paymentService.createPayment(dto);
        return new ResponseEntity<>(ApiResponse.success(response, MessageConstants.PAYMENT_CREATED_SUCCESS), HttpStatus.CREATED);
    }

    @GetMapping("/{referenceId}")
    public ResponseEntity<ApiResponse<PaymentResponse>> getPaymentByReferenceId(@PathVariable String referenceId) {
        PaymentResponse response = paymentService.getPaymentByReferenceId(referenceId);
        return new ResponseEntity<>(ApiResponse.success(response, MessageConstants.PAYMENT_RETRIEVED_SUCCESS), HttpStatus.OK);
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<List<PaymentResponse>>> getPaymentsByUserId(@PathVariable String userId) {
        List<PaymentResponse> responses = paymentService.getPaymentsByUserId(userId);
        return new ResponseEntity<>(ApiResponse.success(responses, MessageConstants.PAYMENT_RETRIEVED_SUCCESS), HttpStatus.OK);
    }
}
