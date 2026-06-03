package com.bank.gch.payment.dto;

/**
 * Projection "fermée" Spring Data : nombre de paiements par statut.
 *
 * <p>Une projection par interface évite de charger des entités complètes :
 * Spring Data implémente dynamiquement l'interface et ne lit que les colonnes
 * correspondant aux getters. Idéal et performant pour le reporting agrégé.</p>
 *
 * <p>Les noms des getters doivent correspondre aux alias des colonnes de la requête.</p>
 */
public interface StatusCountView {

    String getStatus();

    long getCount();
}
