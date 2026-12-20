package com.codingshuttle.razorpay.merchant.dto.request;

import com.Asmit.razorpay.common.enums.Environment;

public record CreateApiKeyRequest(
        Environment environment
) {
}
