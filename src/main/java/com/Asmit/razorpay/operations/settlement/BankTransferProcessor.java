package com.Asmit.razorpay.operations.settlement;

import com.Asmit.razorpay.common.entity.Money;
import com.Asmit.razorpay.operations.settlement.dto.BankTransferResult;

import java.util.UUID;

public interface BankTransferProcessor {

    BankTransferResult initiate(UUID settlementId, UUID merchantId, Money amount,
                                String bankAccount, String ifsc);
}
