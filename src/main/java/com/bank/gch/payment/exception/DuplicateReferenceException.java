package com.bank.gch.payment.exception;

/**
 * Levée lorsqu'on tente de créer un paiement avec une référence déjà existante.
 * Traduite en HTTP 409 (Conflict) par le gestionnaire global d'exceptions.
 */
public class DuplicateReferenceException extends RuntimeException {

    public DuplicateReferenceException(String message) {
        super(message);
    }
}
