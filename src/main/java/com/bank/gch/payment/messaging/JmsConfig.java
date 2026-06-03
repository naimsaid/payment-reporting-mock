package com.bank.gch.payment.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jms.annotation.EnableJms;
import org.springframework.jms.support.converter.MappingJackson2MessageConverter;
import org.springframework.jms.support.converter.MessageConverter;
import org.springframework.jms.support.converter.MessageType;

/**
 * Configuration JMS / ActiveMQ.
 *
 * <p>{@code @EnableJms} active la détection des {@code @JmsListener}.</p>
 *
 * <p>Le {@link MappingJackson2MessageConverter} sérialise/désérialise les
 * messages en JSON (TextMessage). La propriété "_type" porte le nom de la classe
 * cible afin que le consommateur sache reconstruire le bon objet.</p>
 *
 * <p>Le broker est embarqué via le transport {@code vm://} (cf. application.properties),
 * donc aucun serveur ActiveMQ externe n'est nécessaire pour exécuter ou tester.</p>
 */
@Configuration
@EnableJms
public class JmsConfig {

    /** Nom de la file des événements de statut de paiement. */
    public static final String PAYMENT_STATUS_QUEUE = "gch.payment.status";

    @Bean
    public MessageConverter jacksonJmsMessageConverter(ObjectMapper objectMapper) {
        MappingJackson2MessageConverter converter = new MappingJackson2MessageConverter();
        converter.setObjectMapper(objectMapper);
        converter.setTargetType(MessageType.TEXT);
        converter.setTypeIdPropertyName("_type");
        return converter;
    }
}
