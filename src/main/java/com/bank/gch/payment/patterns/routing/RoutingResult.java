package com.bank.gch.payment.patterns.routing;

/**
 * Résultat d'un routage : système de destination + libellé explicatif.
 */
public record RoutingResult(String destinationSystem, String message) {
}
