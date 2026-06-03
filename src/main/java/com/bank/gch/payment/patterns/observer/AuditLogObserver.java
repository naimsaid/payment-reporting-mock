package com.bank.gch.payment.patterns.observer;

import com.bank.gch.payment.domain.Payment;
import com.bank.gch.payment.domain.PaymentStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Observateur concret : journalise (audit) chaque changement de statut.
 *
 * <p>Dans une vraie plateforme critique, la traçabilité est obligatoire ;
 * cet observateur simule l'écriture d'une piste d'audit.</p>
 */
@Component
public class AuditLogObserver implements PaymentObserver {

    private static final Logger log = LoggerFactory.getLogger(AuditLogObserver.class);

    @Override
    public void onStatusChanged(Payment payment, PaymentStatus oldStatus, PaymentStatus newStatus) {
        log.info("AUDIT - paiement {} : {} -> {}", payment.getReference(), oldStatus, newStatus);
    }
}
