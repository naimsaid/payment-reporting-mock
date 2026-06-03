package com.bank.gch.payment.dto;

import java.math.BigDecimal;

/**
 * Projection de reporting : volume quotidien de paiements (requête SQL native).
 *
 * <p>Utilise des fonctions SQL spécifiques (CAST/troncature de date) qui ne
 * s'expriment pas en JPQL : c'est le cas d'usage typique d'une requête native.</p>
 */
public interface DailyVolumeView {

    /** Jour (alias non réservé pour rester portable entre H2/PostgreSQL). */
    String getReportDay();

    long getPaymentCount();

    BigDecimal getTotalAmount();
}
