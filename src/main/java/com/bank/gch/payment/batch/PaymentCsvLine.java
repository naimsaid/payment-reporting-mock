package com.bank.gch.payment.batch;

import java.math.BigDecimal;

/**
 * Représentation d'une ligne du fichier CSV de paiements (flux type CFT).
 *
 * <p>Objet "brut" issu du fichier, avant transformation/validation par
 * l'{@code ItemProcessor} du job batch.</p>
 */
public record PaymentCsvLine(
        String reference,
        String debtorName,
        String creditorName,
        BigDecimal amount,
        String currency,
        String channel
) {
}
