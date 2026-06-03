package com.bank.gch.payment.patterns.routing;

import com.bank.gch.payment.domain.Payment;
import com.bank.gch.payment.domain.PaymentChannel;
import org.springframework.stereotype.Component;

/**
 * Stratégie de routage des virements SEPA (euro, zone européenne).
 *
 * <p>Déclarée {@code @Component} : Spring la détecte automatiquement et
 * l'injectera dans la {@link RoutingStrategyFactory} via une liste.</p>
 */
@Component
public class SepaRoutingStrategy implements RoutingStrategy {

    @Override
    public PaymentChannel supportedChannel() {
        return PaymentChannel.SEPA;
    }

    @Override
    public RoutingResult route(Payment payment) {
        // Règle métier (simplifiée) : SEPA n'accepte que l'euro.
        if (!"EUR".equals(payment.getCurrency())) {
            return new RoutingResult("REJET", "SEPA exige la devise EUR");
        }
        return new RoutingResult("CORE-SEPA", "Routé vers le noyau SEPA");
    }
}
