package com.bank.gch.payment.repository;

import com.bank.gch.payment.domain.Payment;
import com.bank.gch.payment.domain.PaymentChannel;
import com.bank.gch.payment.domain.PaymentStatus;
import com.bank.gch.payment.dto.ChannelStatusReportView;
import com.bank.gch.payment.dto.DailyVolumeView;
import com.bank.gch.payment.dto.StatusCountView;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Repository Spring Data JPA pour {@link Payment}.
 *
 * <p>En héritant de {@link JpaRepository}, on obtient gratuitement le CRUD
 * (save, findById, findAll, delete...) et la pagination. On illustre ici trois
 * façons d'écrire des requêtes, du plus simple au plus puissant :</p>
 * <ol>
 *   <li><b>Query methods dérivées</b> : la requête est déduite du nom de la méthode.</li>
 *   <li><b>JPQL</b> ({@code @Query}) : requête orientée objet/entité, portable.</li>
 *   <li><b>SQL natif</b> ({@code @Query(nativeQuery = true)}) : pleine puissance SQL
 *       pour l'analyse de performances et les agrégations complexes.</li>
 * </ol>
 */
public interface PaymentRepository extends JpaRepository<Payment, Long> {

    // ----------------------------------------------------------------------
    // 1) Query methods dérivées : Spring Data génère la requête depuis le nom
    // ----------------------------------------------------------------------

    Optional<Payment> findByReference(String reference);

    boolean existsByReference(String reference);

    List<Payment> findByStatus(PaymentStatus status);

    Page<Payment> findByChannel(PaymentChannel channel, Pageable pageable);

    // ----------------------------------------------------------------------
    // 2) JPQL : on raisonne sur les ENTITÉS et leurs attributs (pas les tables)
    // ----------------------------------------------------------------------

    /**
     * Recherche multicritère "souple" : chaque paramètre est facultatif (NULL = ignoré).
     * Pattern classique de filtre de reporting évitant N variantes de méthodes.
     */
    @Query("""
            SELECT p FROM Payment p
            WHERE (:status   IS NULL OR p.status = :status)
              AND (:channel  IS NULL OR p.channel = :channel)
              AND (:minAmount IS NULL OR p.amount >= :minAmount)
            ORDER BY p.createdAt DESC
            """)
    List<Payment> search(@Param("status") PaymentStatus status,
                         @Param("channel") PaymentChannel channel,
                         @Param("minAmount") BigDecimal minAmount);

    /** Somme des montants soldés sur une période — agrégation JPQL simple. */
    @Query("""
            SELECT COALESCE(SUM(p.amount), 0) FROM Payment p
            WHERE p.status = com.bank.gch.payment.domain.PaymentStatus.SETTLED
              AND p.createdAt BETWEEN :from AND :to
            """)
    BigDecimal totalSettledAmountBetween(@Param("from") Instant from, @Param("to") Instant to);

    /**
     * Comptage par statut via projection par interface.
     * NB : l'alias {@code count} doit correspondre au getter {@code getCount()}.
     */
    @Query("""
            SELECT p.status AS status, COUNT(p) AS count
            FROM Payment p
            GROUP BY p.status
            ORDER BY COUNT(p) DESC
            """)
    List<StatusCountView> countByStatus();

    // ----------------------------------------------------------------------
    // 3) SQL natif : agrégations / fonctions non exprimables en JPQL
    // ----------------------------------------------------------------------

    /**
     * Reporting croisé canal x statut : volumétrie et montant total.
     * Exemple de requête d'agrégation avec GROUP BY multiple et tri.
     */
    @Query(value = """
            SELECT p.channel               AS channel,
                   p.status                AS status,
                   COUNT(*)                AS paymentCount,
                   COALESCE(SUM(p.amount), 0) AS totalAmount
            FROM payment p
            GROUP BY p.channel, p.status
            ORDER BY p.channel, p.status
            """, nativeQuery = true)
    List<ChannelStatusReportView> reportByChannelAndStatus();

    /**
     * Volume quotidien des paiements.
     * {@code CAST(created_at AS DATE)} tronque l'horodatage à la journée — syntaxe
     * SQL native compatible H2 et PostgreSQL.
     */
    @Query(value = """
            SELECT CAST(p.created_at AS DATE)  AS reportDay,
                   COUNT(*)                    AS paymentCount,
                   COALESCE(SUM(p.amount), 0)  AS totalAmount
            FROM payment p
            GROUP BY CAST(p.created_at AS DATE)
            ORDER BY reportDay DESC
            """, nativeQuery = true)
    List<DailyVolumeView> dailyVolume();

    /**
     * Top des bénéficiaires par montant soldé — illustre HAVING + LIMIT (pagination native).
     */
    @Query(value = """
            SELECT p.creditor_name           AS creditorName,
                   COUNT(*)                  AS paymentCount,
                   COALESCE(SUM(p.amount),0) AS totalAmount
            FROM payment p
            WHERE p.status = 'SETTLED'
            GROUP BY p.creditor_name
            HAVING COUNT(*) >= :minCount
            ORDER BY totalAmount DESC
            LIMIT :limit
            """, nativeQuery = true)
    List<Object[]> topCreditors(@Param("minCount") int minCount, @Param("limit") int limit);
}
