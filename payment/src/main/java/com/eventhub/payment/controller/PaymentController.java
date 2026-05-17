package com.eventhub.payment.controller;

import com.eventhub.payment.dto.PaymentRequest;
import com.eventhub.payment.dto.PaymentResponse;
import com.eventhub.payment.service.PaymentService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {
	private final PaymentService paymentService;

	public PaymentController(PaymentService paymentService) {
		this.paymentService = paymentService;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public PaymentResponse pay(@RequestBody PaymentRequest request) {
		return paymentService.pay(request);
	}

	@GetMapping("/{paymentId}")
	public PaymentResponse get(@PathVariable Long paymentId) {
		return paymentService.get(paymentId);
	}
}
