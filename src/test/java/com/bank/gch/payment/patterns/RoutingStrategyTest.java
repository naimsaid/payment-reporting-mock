package com.bank.gch.payment.patterns;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.bank.gch.payment.domain.Payment;
import com.bank.gch.payment.domain.PaymentChannel;
import com.bank.gch.payment.patterns.routing.CardRoutingStrategy;
import com.bank.gch.payment.patterns.routing.RoutingResult;
import com.bank.gch.payment.patterns.routing.RoutingStrategy;
import com.bank.gch.payment.patterns.routing.RoutingStrategyFactory;
import com.bank.gch.payment.patterns.routing.SepaRoutingStrategy;
import com.bank.gch.payment.patterns.routing.SwiftRoutingStrategy;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Tests des design patterns Strategy + Factory de routage.
 */
class RoutingStrategyTest {

    private Payment payment(String currency, PaymentChannel channel) {
        return new Payment("REF", "D", "C", new BigDecimal("10.00"), currency, channel);
    }

    @Test
    @DisplayName("Factory : retourne la stratégie correspondant au canal")
    void factory_returnsCorrectStrategy() {
        RoutingStrategyFactory factory = new RoutingStrategyFactory(List.of(
                new SepaRoutingStrategy(), new SwiftRoutingStrategy(), new CardRoutingStrategy()));

        assertThat(factory.getStrategy(PaymentChannel.SEPA)).isInstanceOf(SepaRoutingStrategy.class);
        assertThat(factory.getStrategy(PaymentChannel.SWIFT)).isInstanceOf(SwiftRoutingStrategy.class);
        assertThat(factory.getStrategy(PaymentChannel.CARD)).isInstanceOf(CardRoutingStrategy.class);
    }

    @Test
    @DisplayName("Factory : lève une exception si aucune stratégie pour le canal")
    void factory_throwsWhenMissing() {
        // Fabrique volontairement incomplète (seulement SEPA).
        RoutingStrategyFactory factory = new RoutingStrategyFactory(List.of(new SepaRoutingStrategy()));

        assertThatThrownBy(() -> factory.getStrategy(PaymentChannel.SWIFT))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("Strategy SEPA : accepte EUR, rejette les autres devises")
    void sepaStrategy_currencyRule() {
        RoutingStrategy sepa = new SepaRoutingStrategy();

        assertThat(sepa.route(payment("EUR", PaymentChannel.SEPA)).destinationSystem())
                .isEqualTo("CORE-SEPA");
        assertThat(sepa.route(payment("USD", PaymentChannel.SEPA)).destinationSystem())
                .isEqualTo("REJET");
    }

    @Test
    @DisplayName("Strategy SWIFT : route en conservant la devise")
    void swiftStrategy_routes() {
        RoutingResult result = new SwiftRoutingStrategy().route(payment("USD", PaymentChannel.SWIFT));
        assertThat(result.destinationSystem()).isEqualTo("GATEWAY-SWIFT");
        assertThat(result.message()).contains("USD");
    }
}
