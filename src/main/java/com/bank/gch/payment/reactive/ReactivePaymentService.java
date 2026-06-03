package com.bank.gch.payment.reactive;

import com.bank.gch.payment.domain.PaymentStatus;
import com.bank.gch.payment.dto.PaymentResponse;
import com.bank.gch.payment.repository.PaymentRepository;
import java.math.BigDecimal;
import java.time.Duration;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

/**
 * Démonstration de programmation réactive avec <b>Spring Reactor</b>.
 *
 * <p>Deux types fondamentaux :</p>
 * <ul>
 *   <li>{@link Mono} : 0 ou 1 élément (ex: un total, un résultat unique).</li>
 *   <li>{@link Flux} : 0..N éléments (un flux/stream asynchrone).</li>
 * </ul>
 *
 * <p>Rien ne s'exécute tant qu'on ne s'abonne pas (modèle "pull"/lazy). Les
 * opérateurs ({@code map}, {@code filter}, {@code reduce}...) décrivent un
 * pipeline de transformation non bloquant.</p>
 *
 * <p>NB : JPA est une API <em>bloquante</em>. Pour rester non bloquant, on isole
 * les appels base de données sur un ordonnanceur dédié
 * ({@code Schedulers.boundedElastic()}). Une vraie stack réactive de bout en
 * bout utiliserait R2DBC ; ici l'objectif est pédagogique.</p>
 */
@Service
public class ReactivePaymentService {

    private final PaymentRepository paymentRepository;

    public ReactivePaymentService(PaymentRepository paymentRepository) {
        this.paymentRepository = paymentRepository;
    }

    /**
     * Émet en flux les paiements ayant un statut donné.
     * {@code delayElements} simule un débit "streaming" (ex: Server-Sent Events).
     */
    public Flux<PaymentResponse> streamByStatus(PaymentStatus status) {
        return Mono.fromCallable(() -> paymentRepository.findByStatus(status))
                .subscribeOn(Schedulers.boundedElastic()) // appel JPA bloquant isolé
                .flatMapMany(Flux::fromIterable)
                .map(PaymentResponse::from)
                .delayElements(Duration.ofMillis(10));
    }

    /**
     * Calcule de façon réactive le montant total des paiements d'un statut.
     * Illustre la chaîne map -> reduce sur un {@link Flux} agrégé en {@link Mono}.
     */
    public Mono<BigDecimal> totalAmountByStatus(PaymentStatus status) {
        return Mono.fromCallable(() -> paymentRepository.findByStatus(status))
                .subscribeOn(Schedulers.boundedElastic())
                .flatMapMany(Flux::fromIterable)
                .map(payment -> payment.getAmount())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
