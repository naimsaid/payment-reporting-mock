package com.bank.gch.payment.config;

import com.bank.gch.payment.domain.PaymentChannel;
import com.bank.gch.payment.dto.PaymentRequest;
import com.bank.gch.payment.service.PaymentService;
import java.math.BigDecimal;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/**
 * Jeu de données de démonstration, injecté au démarrage (hors profil de test).
 *
 * <p>{@code CommandLineRunner} s'exécute une fois le contexte Spring prêt.
 * {@code @Profile("!test")} évite de polluer les tests automatisés.</p>
 */
@Component
@Profile("!test")
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final PaymentService paymentService;

    public DataInitializer(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @Override
    public void run(String... args) {
        log.info("Initialisation du jeu de données de démonstration...");

        create("PAY-2024-0001", "ACME Corp", "Fournisseur A", "1500.00", "EUR", PaymentChannel.SEPA);
        create("PAY-2024-0002", "ACME Corp", "Fournisseur B", "250.50", "EUR", PaymentChannel.SEPA);
        create("PAY-2024-0003", "Globex SA", "Partner US", "9800.00", "USD", PaymentChannel.SWIFT);
        create("PAY-2024-0004", "Initech", "Boutique en ligne", "75.00", "EUR", PaymentChannel.CARD);
        // Paiement SEPA en USD : sera rejeté par la stratégie de routage SEPA.
        create("PAY-2024-0005", "Initech", "Partner KO", "500.00", "USD", PaymentChannel.SEPA);

        // On fait progresser quelques paiements pour alimenter le reporting.
        paymentService.process("PAY-2024-0001");
        paymentService.process("PAY-2024-0003");
        paymentService.process("PAY-2024-0005"); // -> REJECTED

        log.info("Jeu de données prêt : {} paiements", paymentService.findAll().size());
    }

    private void create(String ref, String debtor, String creditor, String amount,
                        String currency, PaymentChannel channel) {
        paymentService.create(new PaymentRequest(ref, debtor, creditor,
                new BigDecimal(amount), currency, channel));
    }
}
