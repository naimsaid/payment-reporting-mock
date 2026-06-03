package com.bank.gch.payment;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * Test de "fumée" (smoke test) : vérifie que tout le contexte Spring démarre
 * correctement (JPA, Web, Security, Batch, JMS s'assemblent sans erreur).
 *
 * <p>Profil "test" : base jetable + pas de données de démonstration.</p>
 */
@SpringBootTest
@ActiveProfiles("test")
class PaymentReportingMockApplicationTests {

    @Test
    void contextLoads() {
        // Si le contexte ne se charge pas, ce test échoue.
    }
}
