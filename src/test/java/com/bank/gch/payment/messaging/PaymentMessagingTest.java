package com.bank.gch.payment.messaging;

import static org.assertj.core.api.Assertions.assertThat;

import com.bank.gch.payment.domain.PaymentStatus;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * Test d'intégration du messaging JMS/ActiveMQ (broker embarqué vm://).
 *
 * <p>On publie un événement via le producteur et on vérifie que le consommateur
 * ({@code @JmsListener}) le reçoit bien, sérialisé/désérialisé en JSON.</p>
 */
@SpringBootTest
@ActiveProfiles("test")
class PaymentMessagingTest {

    @Autowired
    private PaymentEventProducer producer;
    @Autowired
    private PaymentEventConsumer consumer;

    @Test
    @DisplayName("Un message publié est reçu par le consommateur JMS")
    void publishAndConsume() throws InterruptedException {
        consumer.getReceived().clear();
        PaymentStatusMessage message =
                PaymentStatusMessage.of("PAY-JMS-1", PaymentStatus.SETTLED, "exécuté");

        producer.publish(message);

        // Le messaging est asynchrone : on attend (au plus 5s) la réception.
        PaymentStatusMessage received = consumer.getReceived().poll(5, TimeUnit.SECONDS);

        assertThat(received).isNotNull();
        assertThat(received.reference()).isEqualTo("PAY-JMS-1");
        assertThat(received.status()).isEqualTo(PaymentStatus.SETTLED);
    }
}
