package com.bank.gch.payment.patterns.routing;

import com.bank.gch.payment.domain.Payment;
import com.bank.gch.payment.domain.PaymentChannel;
import org.springframework.stereotype.Component;

/**
 * Stratégie de routage des paiements par carte.
 */
@Component
public class CardRoutingStrategy implements RoutingStrategy {

    @Override
    public PaymentChannel supportedChannel() {
        return PaymentChannel.CARD;
    }

    @Override
    public RoutingResult route(Payment payment) {
        return new RoutingResult("CARD-ACQUIRER", "Routé vers l'acquéreur monétique");
    }
}
