package com.eventhub.payment.mapper;

import com.eventhub.payment.dto.PaymentResponse;
import com.eventhub.payment.model.Payment;
import org.springframework.stereotype.Component;

@Component
public class PaymentMapper {

	public PaymentResponse toResponse(Payment payment) {
		return new PaymentResponse(payment.getId(), payment.getBookingId(), payment.getAmount(),
				payment.getStatus(), payment.getCreatedAt());
	}
}
