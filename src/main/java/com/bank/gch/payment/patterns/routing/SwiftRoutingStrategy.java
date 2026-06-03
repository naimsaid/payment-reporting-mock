package com.bank.gch.payment.patterns.routing;

import com.bank.gch.payment.domain.Payment;
import com.bank.gch.payment.domain.PaymentChannel;
import org.springframework.stereotype.Component;

/**
 * Stratégie de routage des virements internationaux SWIFT (multi-devises).
 */
@Component
public class SwiftRoutingStrategy implements RoutingStrategy {

    @Override
    public PaymentChannel supportedChannel() {
        return PaymentChannel.SWIFT;
    }

    @Override
    public RoutingResult route(Payment payment) {
        return new RoutingResult("GATEWAY-SWIFT",
                "Routé vers la passerelle SWIFT (" + payment.getCurrency() + ")");
    }
}
