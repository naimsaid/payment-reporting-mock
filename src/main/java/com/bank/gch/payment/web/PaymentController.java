package com.bank.gch.payment.web;

import com.bank.gch.payment.dto.PaymentRequest;
import com.bank.gch.payment.dto.PaymentResponse;
import com.bank.gch.payment.service.PaymentService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * API REST de gestion des paiements.
 *
 * <p>{@code @RestController} = {@code @Controller} + {@code @ResponseBody} :
 * les valeurs retournées sont sérialisées en JSON. {@code @Valid} déclenche la
 * validation Bean Validation du corps de requête.</p>
 */
@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    /** Crée un paiement (acquisition). Renvoie 201 Created. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PaymentResponse create(@Valid @RequestBody PaymentRequest request) {
        return PaymentResponse.from(paymentService.create(request));
    }

    /** Fait progresser le paiement dans son cycle de vie (validation -> routage -> exécution). */
    @PostMapping("/{reference}/process")
    public PaymentResponse process(@PathVariable String reference) {
        return PaymentResponse.from(paymentService.process(reference));
    }

    @GetMapping("/{reference}")
    public PaymentResponse getByReference(@PathVariable String reference) {
        return PaymentResponse.from(paymentService.getByReference(reference));
    }

    @GetMapping
    public ResponseEntity<List<PaymentResponse>> findAll() {
        List<PaymentResponse> payments = paymentService.findAll().stream()
                .map(PaymentResponse::from)
                .toList();
        return ResponseEntity.ok(payments);
    }
}
