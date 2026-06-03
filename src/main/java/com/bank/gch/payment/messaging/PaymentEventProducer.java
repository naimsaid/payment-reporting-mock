package com.bank.gch.payment.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Component;

/**
 * Producteur JMS : publie les événements de statut sur la file ActiveMQ.
 *
 * <p>{@link JmsTemplate} encapsule l'envoi (connexion, session, conversion).
 * {@code convertAndSend} applique le {@code MessageConverter} configuré pour
 * transformer l'objet en message JSON.</p>
 */
@Component
public class PaymentEventProducer {

    private static final Logger log = LoggerFactory.getLogger(PaymentEventProducer.class);

    private final JmsTemplate jmsTemplate;

    public PaymentEventProducer(JmsTemplate jmsTemplate) {
        this.jmsTemplate = jmsTemplate;
    }

    /**
     * Publie un événement de statut de manière asynchrone.
     *
     * @param message événement à publier
     */
    public void publish(PaymentStatusMessage message) {
        log.info("Publication événement sur '{}' : {}", JmsConfig.PAYMENT_STATUS_QUEUE, message);
        jmsTemplate.convertAndSend(JmsConfig.PAYMENT_STATUS_QUEUE, message);
    }
}
