package com.Asmit.razorpay.payment.service.impl;

import com.Asmit.razorpay.common.enums.PaymentStatus;
import com.Asmit.razorpay.payment.api.PaymentLookupService;
import com.Asmit.razorpay.payment.entity.Payment;
import com.Asmit.razorpay.payment.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentLookupServiceImpl implements PaymentLookupService {

    private final PaymentRepository paymentRepository;

    @Override
    public List<Payment> findUnsettledCapturedPayments(UUID merchantId) {
        return paymentRepository.findByMerchantIdAndStatusForUpdate(merchantId, PaymentStatus.CAPTURED);
    }
}













