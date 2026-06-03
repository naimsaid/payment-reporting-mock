package com.bank.gch.payment.patterns.routing;

import com.bank.gch.payment.domain.PaymentChannel;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

/**
 * Design pattern <b>Factory</b> (fabrique) couplé au pattern Strategy.
 *
 * <p>Spring injecte automatiquement <em>toutes</em> les implémentations de
 * {@link RoutingStrategy} disponibles dans le contexte (injection d'une
 * {@code List}). La fabrique les indexe par canal afin de fournir, à la demande,
 * la bonne stratégie sans connaître les classes concrètes.</p>
 *
 * <p>Avantage : pour supporter un nouveau canal, il suffit d'ajouter une classe
 * {@code @Component} ; aucune modification ici (extensibilité).</p>
 */
@Component
public class RoutingStrategyFactory {

    private final Map<PaymentChannel, RoutingStrategy> strategiesByChannel =
            new EnumMap<>(PaymentChannel.class);

    /**
     * @param strategies toutes les stratégies déclarées dans l'application,
     *                   injectées par Spring (Dependency Injection).
     */
    public RoutingStrategyFactory(List<RoutingStrategy> strategies) {
        for (RoutingStrategy strategy : strategies) {
            this.strategiesByChannel.put(strategy.supportedChannel(), strategy);
        }
    }

    /**
     * Retourne la stratégie adaptée au canal.
     *
     * @param channel canal de paiement
     * @return la stratégie correspondante
     * @throws IllegalArgumentException si aucune stratégie n'est enregistrée
     */
    public RoutingStrategy getStrategy(PaymentChannel channel) {
        RoutingStrategy strategy = strategiesByChannel.get(channel);
        if (strategy == null) {
            throw new IllegalArgumentException("Aucune stratégie de routage pour le canal : " + channel);
        }
        return strategy;
    }
}
