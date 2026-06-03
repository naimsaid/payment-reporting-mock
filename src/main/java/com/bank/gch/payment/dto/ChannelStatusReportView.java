package com.bank.gch.payment.dto;

import java.math.BigDecimal;

/**
 * Projection de reporting croisé : volumétrie et montant total par canal ET par statut.
 *
 * <p>Alimentée par une requête d'agrégation (GROUP BY channel, status).
 * C'est typiquement le genre de tableau de bord attendu par un client Corporate.</p>
 */
public interface ChannelStatusReportView {

    String getChannel();

    String getStatus();

    long getPaymentCount();

    BigDecimal getTotalAmount();
}
