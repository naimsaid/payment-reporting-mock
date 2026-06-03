package com.bank.gch.payment;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Point d'entrée de l'application mock "Payment Reporting" (domaine GCH).
 *
 * <p>{@code @SpringBootApplication} regroupe :</p>
 * <ul>
 *   <li>{@code @Configuration} : classe de configuration Spring.</li>
 *   <li>{@code @EnableAutoConfiguration} : auto-configuration (JPA, Web, Security, Batch, JMS...).</li>
 *   <li>{@code @ComponentScan} : détection des composants du package {@code com.bank.gch.payment}.</li>
 * </ul>
 */
@SpringBootApplication
public class PaymentReportingMockApplication {

    public static void main(String[] args) {
        SpringApplication.run(PaymentReportingMockApplication.class, args);
    }
}
