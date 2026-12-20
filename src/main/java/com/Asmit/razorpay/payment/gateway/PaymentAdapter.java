package com.Asmit.razorpay.payment.gateway;

import com.Asmit.razorpay.payment.gateway.dto.PaymentRequest;
import com.Asmit.razorpay.payment.gateway.dto.PaymentResult;

import java.util.UUID;

public interface PaymentAdapter {

    PaymentResult initiate(PaymentRequest request);

    PaymentResult capture(UUID paymentId);
}
