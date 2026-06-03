package com.bank.gch.payment.dto;

import com.bank.gch.payment.domain.Payment;
import com.bank.gch.payment.domain.PaymentChannel;
import com.bank.gch.payment.domain.PaymentStatus;
import java.math.BigDecimal;
import java.time.Instant;

/**
 * Représentation exposée d'un paiement (sortie de l'API REST).
 *
 * <p>On ne renvoie jamais directement l'entité JPA au client : un DTO découple
 * le modèle de persistance du contrat d'API (sécurité, stabilité, pas de
 * problème de lazy-loading / sérialisation cyclique).</p>
 */
public record PaymentResponse(
        Long id,
        String reference,
        String debtorName,
        String creditorName,
        BigDecimal amount,
        String currency,
        PaymentChannel channel,
        PaymentStatus status,
        Instant createdAt,
        Instant updatedAt
) {

    /** Fabrique un DTO à partir de l'entité (mapping centralisé). */
    public static PaymentResponse from(Payment payment) {
        return new PaymentResponse(
                payment.getId(),
                payment.getReference(),
                payment.getDebtorName(),
                payment.getCreditorName(),
                payment.getAmount(),
                payment.getCurrency(),
                payment.getChannel(),
                payment.getStatus(),
                payment.getCreatedAt(),
                payment.getUpdatedAt()
        );
    }
}
