package com.bank.gch.payment.domain;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Entité JPA représentant un paiement.
 *
 * <p>C'est l'agrégat central du domaine : un paiement possède un historique
 * d'événements ({@link PaymentEvent}) retraçant ses changements de statut.</p>
 *
 * <p>Concepts JPA / Hibernate illustrés :</p>
 * <ul>
 *   <li>{@code @Entity} / {@code @Table} : mapping objet-relationnel d'une table.</li>
 *   <li>{@code @Id} + {@code @GeneratedValue} : clé primaire auto-générée.</li>
 *   <li>{@code @Enumerated(EnumType.STRING)} : stockage lisible des enums (et non un index fragile).</li>
 *   <li>{@code @OneToMany} : relation 1-N avec cascade et chargement paresseux (LAZY par défaut).</li>
 *   <li>Callbacks {@code @PrePersist} / {@code @PreUpdate} : horodatage automatique.</li>
 * </ul>
 */
@Entity
@Table(
        name = "payment",
        indexes = {
                // Index pour accélérer les recherches de reporting les plus fréquentes.
                @Index(name = "idx_payment_status", columnList = "status"),
                @Index(name = "idx_payment_channel", columnList = "channel"),
                @Index(name = "idx_payment_created_at", columnList = "createdAt")
        }
)
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Référence métier unique du paiement (ex: "PAY-2024-000123"). */
    @Column(nullable = false, unique = true, length = 64)
    private String reference;

    /** Donneur d'ordre (client émetteur). */
    @Column(nullable = false, length = 140)
    private String debtorName;

    /** Bénéficiaire. */
    @Column(nullable = false, length = 140)
    private String creditorName;

    /** Montant. {@link BigDecimal} est obligatoire en finance (jamais double/float). */
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    /** Devise ISO-4217 (EUR, USD...). */
    @Column(nullable = false, length = 3)
    private String currency;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private PaymentChannel channel;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private PaymentStatus status;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    /**
     * Historique des événements de statut.
     * {@code cascade = ALL} + {@code orphanRemoval} : les événements vivent et meurent avec le paiement.
     */
    @OneToMany(mappedBy = "payment", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("timestamp ASC")
    private List<PaymentEvent> events = new ArrayList<>();

    /** Constructeur sans argument requis par JPA/Hibernate. */
    protected Payment() {
    }

    public Payment(String reference, String debtorName, String creditorName,
                   BigDecimal amount, String currency, PaymentChannel channel) {
        this.reference = reference;
        this.debtorName = debtorName;
        this.creditorName = creditorName;
        this.amount = amount;
        this.currency = currency;
        this.channel = channel;
        this.status = PaymentStatus.RECEIVED;
    }

    /**
     * Ajoute un événement à l'historique et synchronise le statut courant.
     * Méthode "helper" qui garde la cohérence des deux côtés de la relation bidirectionnelle.
     *
     * @param status  nouveau statut
     * @param message libellé explicatif (motif de rejet, info de routage...)
     */
    public void addEvent(PaymentStatus status, String message) {
        PaymentEvent event = new PaymentEvent(this, status, message);
        this.events.add(event);
        this.status = status;
    }

    @PrePersist
    void onCreate() {
        Instant now = Instant.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        this.updatedAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public String getReference() {
        return reference;
    }

    public String getDebtorName() {
        return debtorName;
    }

    public String getCreditorName() {
        return creditorName;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getCurrency() {
        return currency;
    }

    public PaymentChannel getChannel() {
        return channel;
    }

    public PaymentStatus getStatus() {
        return status;
    }

    public void setStatus(PaymentStatus status) {
        this.status = status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public List<PaymentEvent> getEvents() {
        return events;
    }
}
