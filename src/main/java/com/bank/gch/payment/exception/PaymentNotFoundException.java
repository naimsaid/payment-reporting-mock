package com.bank.gch.payment.exception;

/**
 * Levée lorsqu'aucun paiement ne correspond à la référence/identifiant demandé.
 * Traduite en HTTP 404 par le gestionnaire global d'exceptions.
 */
public class PaymentNotFoundException extends RuntimeException {

    public PaymentNotFoundException(String message) {
        super(message);
    }
}
