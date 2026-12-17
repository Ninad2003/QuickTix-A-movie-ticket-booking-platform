package com.quicktix.ticketing.payment.controller;

import com.quicktix.ticketing.payment.dto.response.ApiResponse;
import com.quicktix.ticketing.payment.dto.response.PaymentResponse;
import com.quicktix.ticketing.payment.service.PaymentService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/payments/mock")
@RequiredArgsConstructor
@ConditionalOnProperty(name = "quicktix.payment.mode", havingValue = "dummy")
public class DummyPaymentController {

    private final PaymentService paymentService;

    @PostMapping("/complete")
    public ResponseEntity<ApiResponse<PaymentResponse>> completePayment(
            @Valid @RequestBody DummyPaymentRequest request) {
        PaymentResponse response = paymentService.completeMockPayment(
                request.razorpayOrderId(), request.successful());
        return ResponseEntity.ok(ApiResponse.success("Dummy payment result recorded", response));
    }

    public record DummyPaymentRequest(
            @NotBlank String razorpayOrderId,
            @NotNull Boolean successful) {
    }
}
