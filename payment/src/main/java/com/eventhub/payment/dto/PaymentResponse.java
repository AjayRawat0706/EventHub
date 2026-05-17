package com.eventhub.payment.dto;

import com.eventhub.payment.model.PaymentStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaymentResponse {
	private Long paymentId;
	private Long bookingId;
	private BigDecimal amount;
	private PaymentStatus paymentStatus;
	private Instant createdAt;
}
