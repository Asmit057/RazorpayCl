package com.Asmit.razorpay.payment.mapper;

import com.Asmit.razorpay.payment.dto.response.OrderResponse;
import com.Asmit.razorpay.payment.entity.OrderRecord;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface OrderMapper {

    OrderResponse toResponse(OrderRecord orderRecord);
}
