package com.bank.gch.payment.web;

import com.bank.gch.payment.domain.PaymentStatus;
import com.bank.gch.payment.dto.PaymentResponse;
import com.bank.gch.payment.reactive.ReactivePaymentService;
import java.math.BigDecimal;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * API REST réactive (Spring Reactor).
 *
 * <p>Spring MVC sait retourner des types réactifs : un {@link Mono} est résolu
 * de façon asynchrone, et un {@link Flux} produit en {@code text/event-stream}
 * devient un flux Server-Sent Events (streaming temps réel vers le client).</p>
 */
@RestController
@RequestMapping("/api/reactive")
public class ReactiveController {

    private final ReactivePaymentService reactivePaymentService;

    public ReactiveController(ReactivePaymentService reactivePaymentService) {
        this.reactivePaymentService = reactivePaymentService;
    }

    /** Flux SSE des paiements d'un statut donné. */
    @GetMapping(value = "/payments/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<PaymentResponse> stream(@RequestParam(defaultValue = "RECEIVED") PaymentStatus status) {
        return reactivePaymentService.streamByStatus(status);
    }

    /** Montant total réactif pour un statut donné. */
    @GetMapping("/payments/total")
    public Mono<BigDecimal> total(@RequestParam(defaultValue = "SETTLED") PaymentStatus status) {
        return reactivePaymentService.totalAmountByStatus(status);
    }
}
