package com.bank.gch.payment.patterns.observer;

import com.bank.gch.payment.domain.Payment;
import com.bank.gch.payment.domain.PaymentStatus;

/**
 * Design pattern <b>Observer</b> — interface de l'observateur.
 *
 * <p>Permet à plusieurs composants de réagir à un changement de statut sans que
 * l'émetteur (le "sujet") ne les connaisse explicitement. C'est du découplage :
 * on peut ajouter/retirer des observateurs (audit, métriques, alertes...) sans
 * modifier la logique métier.</p>
 */
public interface PaymentObserver {

    /**
     * Appelé lorsqu'un paiement change de statut.
     *
     * @param payment   le paiement concerné
     * @param oldStatus statut précédent
     * @param newStatus nouveau statut
     */
    void onStatusChanged(Payment payment, PaymentStatus oldStatus, PaymentStatus newStatus);
}
