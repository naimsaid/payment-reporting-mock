package com.bank.gch.payment.patterns.routing;

import com.bank.gch.payment.domain.Payment;
import com.bank.gch.payment.domain.PaymentChannel;

/**
 * Design pattern <b>Strategy</b>.
 *
 * <p>Le routage d'un paiement diffère selon le canal (SEPA, SWIFT, CARD).
 * Plutôt qu'un gros {@code switch}/{@code if-else} difficile à maintenir, on
 * définit une famille d'algorithmes interchangeables derrière cette interface
 * commune. Ajouter un nouveau canal = ajouter une nouvelle implémentation,
 * sans toucher au code existant (principe Ouvert/Fermé).</p>
 */
public interface RoutingStrategy {

    /** Canal pris en charge par cette stratégie. */
    PaymentChannel supportedChannel();

    /**
     * Détermine le système aval vers lequel router le paiement.
     *
     * @param payment paiement à router
     * @return résultat du routage (système cible + message)
     */
    RoutingResult route(Payment payment);
}
