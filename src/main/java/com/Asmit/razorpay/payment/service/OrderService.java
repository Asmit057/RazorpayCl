package com.Asmit.razorpay.payment.service;

import com.Asmit.razorpay.payment.dto.request.CreateOrderRequest;
import com.Asmit.razorpay.payment.dto.response.OrderResponse;
import com.Asmit.razorpay.payment.dto.response.PaymentResponse;

import java.util.List;
import java.util.UUID;

public interface OrderService {
    OrderResponse create(UUID merchantId, CreateOrderRequest request);

    OrderResponse getById(UUID merchantId, UUID orderId);

    OrderResponse cancel(UUID merchantId, UUID orderId);

    List<PaymentResponse> listPayments(UUID merchantId, UUID orderId);
}
