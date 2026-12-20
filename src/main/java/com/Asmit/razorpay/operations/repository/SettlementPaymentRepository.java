package com.Asmit.razorpay.operations.repository;

import com.Asmit.razorpay.operations.entity.SettlementPayment;
import com.Asmit.razorpay.operations.entity.SettlementPaymentId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SettlementPaymentRepository extends JpaRepository<SettlementPayment, SettlementPaymentId> {
}
