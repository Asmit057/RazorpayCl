package com.Asmit.razorpay.payment.processor;

import com.Asmit.razorpay.payment.processor.dto.PaymentProcessorRequest;
import com.Asmit.razorpay.payment.processor.dto.PaymentProcessorResponse;

public interface PaymentProcessor {

    PaymentProcessorResponse charge(PaymentProcessorRequest request);

}
