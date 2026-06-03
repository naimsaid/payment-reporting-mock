package com.bank.gch.payment.messaging;

import com.bank.gch.payment.domain.PaymentStatus;
import java.io.Serializable;
import java.time.Instant;

/**
 * Message métier publié sur la file ActiveMQ à chaque changement de statut.
 *
 * <p>C'est un contrat d'échange asynchrone entre applications (découplage par
 * messaging). Il est sérialisé en JSON par le {@code MessageConverter}.</p>
 *
 * <p>Implémente {@link Serializable} par bonne pratique pour un objet transporté.</p>
 */
public record PaymentStatusMessage(
        String reference,
        PaymentStatus status,
        String message,
        Instant occurredAt
) implements Serializable {

    public static PaymentStatusMessage of(String reference, PaymentStatus status, String message) {
        return new PaymentStatusMessage(reference, status, message, Instant.now());
    }
}
