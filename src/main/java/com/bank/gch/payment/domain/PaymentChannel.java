package com.bank.gch.payment.domain;

/**
 * Canal / réseau de paiement par lequel transite l'opération.
 *
 * <p>Le canal détermine notamment la stratégie de routage (cf. design pattern Strategy)
 * et certaines règles métier (délais, devises autorisées...).</p>
 */
public enum PaymentChannel {

    /** Virement européen en euros (Single Euro Payments Area). */
    SEPA,

    /** Virement international (réseau SWIFT), multi-devises. */
    SWIFT,

    /** Paiement par carte. */
    CARD
}
