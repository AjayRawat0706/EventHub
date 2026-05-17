package com.eventhub.payment.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
public class PaymentRequest {
	private Long bookingId;
	private BigDecimal amount;
	private boolean forceFailure;
}
