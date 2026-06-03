package com.bank.gch.payment.patterns.observer;

import com.bank.gch.payment.domain.Payment;
import com.bank.gch.payment.domain.PaymentStatus;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import org.springframework.stereotype.Component;

/**
 * Design pattern <b>Observer</b> — le "sujet" (observable).
 *
 * <p>Maintient la liste des observateurs et les notifie d'un changement de statut.
 * Spring injecte ici la liste de tous les {@link PaymentObserver} déclarés, mais
 * on expose aussi {@code register}/{@code unregister} pour montrer le mécanisme
 * d'abonnement dynamique propre au pattern.</p>
 *
 * <p>{@link CopyOnWriteArrayList} rend la notification sûre en environnement
 * concurrent (lecture sans verrou).</p>
 */
@Component
public class PaymentStatusSubject {

    private final List<PaymentObserver> observers = new CopyOnWriteArrayList<>();

    /**
     * @param observers observateurs détectés automatiquement par Spring
     */
    public PaymentStatusSubject(List<PaymentObserver> observers) {
        this.observers.addAll(observers);
    }

    public void register(PaymentObserver observer) {
        observers.add(observer);
    }

    public void unregister(PaymentObserver observer) {
        observers.remove(observer);
    }

    public int observerCount() {
        return observers.size();
    }

    /** Notifie tous les observateurs du changement de statut. */
    public void notifyStatusChanged(Payment payment, PaymentStatus oldStatus, PaymentStatus newStatus) {
        for (PaymentObserver observer : observers) {
            observer.onStatusChanged(payment, oldStatus, newStatus);
        }
    }
}
