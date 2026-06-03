package com.bank.gch.payment.domain;

/**
 * Statuts couvrant le cycle de vie d'un paiement dans la plateforme de reporting GCH.
 *
 * <p>Le cycle de vie reflète les grandes étapes métier décrites dans le contexte :
 * acquisition -> traitement/routage -> suivi des statuts -> reporting final.</p>
 *
 * <p>Une {@code enum} Java est ici plus sûre qu'une simple chaîne de caractères :
 * le compilateur garantit que seules des valeurs valides circulent dans le code.</p>
 */
public enum PaymentStatus {

    /** Paiement reçu du client (acquisition), pas encore traité. */
    RECEIVED,

    /** Paiement validé fonctionnellement (montant, devise, bénéficiaire cohérents). */
    VALIDATED,

    /** Paiement routé vers le bon système de paiement / noyau comptable. */
    ROUTED,

    /** Paiement exécuté avec succès auprès du système aval. */
    SETTLED,

    /** Paiement rejeté (validation KO, fonds insuffisants, bénéficiaire invalide...). */
    REJECTED;

    /**
     * Indique si le statut est terminal (plus aucune transition possible).
     * Utile pour le reporting : on ne relance pas un paiement déjà soldé ou rejeté.
     *
     * @return {@code true} si le statut est final
     */
    public boolean isTerminal() {
        return this == SETTLED || this == REJECTED;
    }
}
