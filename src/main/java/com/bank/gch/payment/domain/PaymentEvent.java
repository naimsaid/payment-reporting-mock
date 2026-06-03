package com.bank.gch.payment.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.Instant;

/**
 * Événement d'historique d'un paiement : trace chaque changement de statut.
 *
 * <p>La traçabilité est une exigence forte du domaine paiement (activité critique).
 * Chaque transition est donc persistée plutôt que d'écraser simplement le statut.</p>
 *
 * <p>Illustre le côté "N" d'une relation {@code @ManyToOne} avec chargement
 * paresseux ({@code FetchType.LAZY}) pour éviter de charger le paiement parent
 * tant qu'on n'en a pas besoin.</p>
 */
@Entity
@Table(name = "payment_event")
public class PaymentEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "payment_id", nullable = false)
    private Payment payment;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private PaymentStatus status;

    @Column(length = 255)
    private String message;

    @Column(nullable = false, updatable = false)
    private Instant timestamp;

    protected PaymentEvent() {
    }

    public PaymentEvent(Payment payment, PaymentStatus status, String message) {
        this.payment = payment;
        this.status = status;
        this.message = message;
    }

    @PrePersist
    void onCreate() {
        this.timestamp = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public Payment getPayment() {
        return payment;
    }

    public PaymentStatus getStatus() {
        return status;
    }

    public String getMessage() {
        return message;
    }

    public Instant getTimestamp() {
        return timestamp;
    }
}
