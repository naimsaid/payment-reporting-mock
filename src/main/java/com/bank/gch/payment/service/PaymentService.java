package com.bank.gch.payment.service;

import com.bank.gch.payment.domain.Payment;
import com.bank.gch.payment.domain.PaymentStatus;
import com.bank.gch.payment.dto.PaymentRequest;
import com.bank.gch.payment.exception.DuplicateReferenceException;
import com.bank.gch.payment.exception.PaymentNotFoundException;
import com.bank.gch.payment.messaging.PaymentEventProducer;
import com.bank.gch.payment.messaging.PaymentStatusMessage;
import com.bank.gch.payment.patterns.observer.PaymentStatusSubject;
import com.bank.gch.payment.patterns.routing.RoutingResult;
import com.bank.gch.payment.patterns.routing.RoutingStrategy;
import com.bank.gch.payment.patterns.routing.RoutingStrategyFactory;
import com.bank.gch.payment.repository.PaymentRepository;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service métier orchestrant le cycle de vie d'un paiement.
 *
 * <p>Point de convergence de plusieurs briques pédagogiques :</p>
 * <ul>
 *   <li>Persistance via {@link PaymentRepository} (Spring Data JPA).</li>
 *   <li>Routage via la fabrique de stratégies (patterns Strategy + Factory).</li>
 *   <li>Notification in-process via le sujet observable (pattern Observer).</li>
 *   <li>Publication d'événements vers d'autres systèmes via JMS/ActiveMQ.</li>
 * </ul>
 *
 * <p>{@code @Transactional} garantit l'atomicité : si une étape échoue, tout est
 * annulé (rollback), ce qui est essentiel sur des flux financiers.</p>
 */
@Service
@Transactional
public class PaymentService {

    private static final Logger log = LoggerFactory.getLogger(PaymentService.class);

    private final PaymentRepository paymentRepository;
    private final RoutingStrategyFactory routingStrategyFactory;
    private final PaymentStatusSubject statusSubject;
    private final PaymentEventProducer eventProducer;

    public PaymentService(PaymentRepository paymentRepository,
                          RoutingStrategyFactory routingStrategyFactory,
                          PaymentStatusSubject statusSubject,
                          PaymentEventProducer eventProducer) {
        this.paymentRepository = paymentRepository;
        this.routingStrategyFactory = routingStrategyFactory;
        this.statusSubject = statusSubject;
        this.eventProducer = eventProducer;
    }

    /**
     * Crée (acquisition) un nouveau paiement au statut RECEIVED.
     *
     * @throws DuplicateReferenceException si la référence existe déjà
     */
    public Payment create(PaymentRequest request) {
        if (paymentRepository.existsByReference(request.reference())) {
            throw new DuplicateReferenceException("Référence déjà existante : " + request.reference());
        }
        Payment payment = new Payment(
                request.reference(),
                request.debtorName(),
                request.creditorName(),
                request.amount(),
                request.currency(),
                request.channel());
        payment.addEvent(PaymentStatus.RECEIVED, "Paiement reçu");
        Payment saved = paymentRepository.save(payment);
        publishStatus(saved, PaymentStatus.RECEIVED, PaymentStatus.RECEIVED, "Paiement reçu");
        return saved;
    }

    /**
     * Fait progresser un paiement : validation -> routage -> exécution.
     * Illustre l'usage de la stratégie de routage selon le canal.
     */
    public Payment process(String reference) {
        Payment payment = getByReference(reference);

        // Étape 1 : validation
        transition(payment, PaymentStatus.VALIDATED, "Validation fonctionnelle OK");

        // Étape 2 : routage via la stratégie adaptée au canal (pattern Strategy)
        RoutingStrategy strategy = routingStrategyFactory.getStrategy(payment.getChannel());
        RoutingResult routing = strategy.route(payment);
        if ("REJET".equals(routing.destinationSystem())) {
            transition(payment, PaymentStatus.REJECTED, routing.message());
            return payment;
        }
        transition(payment, PaymentStatus.ROUTED, routing.message());

        // Étape 3 : exécution (settlement)
        transition(payment, PaymentStatus.SETTLED, "Paiement exécuté vers " + routing.destinationSystem());
        return payment;
    }

    /**
     * Applique une transition de statut : met à jour l'entité, notifie les
     * observateurs (Observer) et publie l'événement sur ActiveMQ (JMS).
     */
    private void transition(Payment payment, PaymentStatus newStatus, String message) {
        PaymentStatus old = payment.getStatus();
        payment.addEvent(newStatus, message);
        statusSubject.notifyStatusChanged(payment, old, newStatus);
        publishStatus(payment, old, newStatus, message);
    }

    private void publishStatus(Payment payment, PaymentStatus old, PaymentStatus newStatus, String message) {
        try {
            eventProducer.publish(PaymentStatusMessage.of(payment.getReference(), newStatus, message));
        } catch (RuntimeException ex) {
            // On ne casse pas le flux métier si le messaging est indisponible : on trace.
            log.warn("Echec publication JMS pour {} ({} -> {}) : {}",
                    payment.getReference(), old, newStatus, ex.getMessage());
        }
    }

    @Transactional(readOnly = true)
    public Payment getByReference(String reference) {
        return paymentRepository.findByReference(reference)
                .orElseThrow(() -> new PaymentNotFoundException("Paiement introuvable : " + reference));
    }

    @Transactional(readOnly = true)
    public List<Payment> findAll() {
        return paymentRepository.findAll();
    }
}
