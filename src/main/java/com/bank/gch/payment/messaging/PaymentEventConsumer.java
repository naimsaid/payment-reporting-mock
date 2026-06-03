package com.bank.gch.payment.messaging;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;

/**
 * Consommateur JMS : reçoit les événements de statut depuis la file ActiveMQ.
 *
 * <p>La méthode annotée {@code @JmsListener} est invoquée automatiquement par le
 * conteneur d'écoute pour chaque message ; la désérialisation JSON -> objet est
 * faite par le {@code MessageConverter}.</p>
 *
 * <p>Les messages reçus sont déposés dans une {@link BlockingQueue} afin de
 * pouvoir les vérifier facilement dans un test d'intégration.</p>
 */
@Component
public class PaymentEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(PaymentEventConsumer.class);

    private final BlockingQueue<PaymentStatusMessage> received = new LinkedBlockingQueue<>();

    @JmsListener(destination = JmsConfig.PAYMENT_STATUS_QUEUE)
    public void onMessage(PaymentStatusMessage message) {
        log.info("Réception événement : {}", message);
        received.add(message);
    }

    /** Expose la file des messages reçus (utilisé par les tests). */
    public BlockingQueue<PaymentStatusMessage> getReceived() {
        return received;
    }
}
