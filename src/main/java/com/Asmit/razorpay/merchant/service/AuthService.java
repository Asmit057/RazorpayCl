package com.Asmit.razorpay.merchant.service;

import com.Asmit.razorpay.merchant.dto.request.LoginRequest;
import com.Asmit.razorpay.merchant.dto.request.MerchantSignupRequest;
import com.Asmit.razorpay.merchant.dto.response.LoginResponse;
import com.Asmit.razorpay.merchant.dto.response.MerchantResponse;
import jakarta.validation.Valid;
import org.jspecify.annotations.Nullable;

public interface AuthService {
    MerchantResponse signup(MerchantSignupRequest request);

    LoginResponse login(LoginRequest request);
}
