package com.bank.gch.payment.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.bank.gch.payment.domain.Payment;
import com.bank.gch.payment.domain.PaymentChannel;
import com.bank.gch.payment.domain.PaymentStatus;
import com.bank.gch.payment.dto.ChannelStatusReportView;
import com.bank.gch.payment.dto.DailyVolumeView;
import com.bank.gch.payment.dto.StatusCountView;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

/**
 * Tests des requêtes du repository (JPQL + SQL natif) avec {@code @DataJpaTest}.
 *
 * <p>{@code @DataJpaTest} configure une base H2 en mémoire et n'instancie que la
 * couche de persistance (rapide, transactionnel, rollback automatique). C'est la
 * "tranche" (slice) idéale pour valider du SQL.</p>
 */
@DataJpaTest
class PaymentRepositoryTest {

    @Autowired
    private PaymentRepository repository;

    @BeforeEach
    void seed() {
        // 2 SEPA soldés vers le même bénéficiaire, 1 SWIFT routé, 1 CARD reçu.
        repository.save(settled("R1", "Beneficiaire A", "100.00", "EUR", PaymentChannel.SEPA));
        repository.save(settled("R2", "Beneficiaire A", "200.00", "EUR", PaymentChannel.SEPA));
        repository.save(routed("R3", "Beneficiaire B", "300.00", "USD", PaymentChannel.SWIFT));
        repository.save(new Payment("R4", "D", "Beneficiaire C", new BigDecimal("50.00"), "EUR", PaymentChannel.CARD));
    }

    private Payment settled(String ref, String creditor, String amount, String ccy, PaymentChannel ch) {
        Payment p = new Payment(ref, "Donneur", creditor, new BigDecimal(amount), ccy, ch);
        p.addEvent(PaymentStatus.SETTLED, "ok");
        return p;
    }

    private Payment routed(String ref, String creditor, String amount, String ccy, PaymentChannel ch) {
        Payment p = new Payment(ref, "Donneur", creditor, new BigDecimal(amount), ccy, ch);
        p.addEvent(PaymentStatus.ROUTED, "routed");
        return p;
    }

    @Test
    @DisplayName("Query method dérivée : findByReference")
    void findByReference() {
        assertThat(repository.findByReference("R1")).isPresent();
        assertThat(repository.findByReference("UNKNOWN")).isEmpty();
    }

    @Test
    @DisplayName("JPQL search : filtres optionnels (NULL = ignoré)")
    void searchWithOptionalFilters() {
        assertThat(repository.search(PaymentStatus.SETTLED, null, null)).hasSize(2);
        assertThat(repository.search(null, PaymentChannel.SWIFT, null)).hasSize(1);
        assertThat(repository.search(null, null, new BigDecimal("250.00"))).hasSize(1); // seul R3 (300)
        assertThat(repository.search(null, null, null)).hasSize(4);
    }

    @Test
    @DisplayName("JPQL agrégation : totalSettledAmountBetween")
    void totalSettledAmount() {
        Instant from = Instant.now().minus(1, ChronoUnit.DAYS);
        Instant to = Instant.now().plus(1, ChronoUnit.DAYS);
        assertThat(repository.totalSettledAmountBetween(from, to))
                .isEqualByComparingTo("300.00"); // 100 + 200
    }

    @Test
    @DisplayName("JPQL projection : countByStatus")
    void countByStatus() {
        List<StatusCountView> counts = repository.countByStatus();
        assertThat(counts).isNotEmpty();
        long settled = counts.stream()
                .filter(c -> c.getStatus().equals(PaymentStatus.SETTLED.name()))
                .mapToLong(StatusCountView::getCount).findFirst().orElse(0);
        assertThat(settled).isEqualTo(2);
    }

    @Test
    @DisplayName("SQL natif : reportByChannelAndStatus")
    void reportByChannelAndStatus() {
        List<ChannelStatusReportView> report = repository.reportByChannelAndStatus();
        ChannelStatusReportView sepaSettled = report.stream()
                .filter(r -> r.getChannel().equals("SEPA") && r.getStatus().equals("SETTLED"))
                .findFirst().orElseThrow();
        assertThat(sepaSettled.getPaymentCount()).isEqualTo(2);
        assertThat(sepaSettled.getTotalAmount()).isEqualByComparingTo("300.00");
    }

    @Test
    @DisplayName("SQL natif : dailyVolume agrège par jour")
    void dailyVolume() {
        List<DailyVolumeView> volume = repository.dailyVolume();
        assertThat(volume).isNotEmpty();
        long total = volume.stream().mapToLong(DailyVolumeView::getPaymentCount).sum();
        assertThat(total).isEqualTo(4);
    }

    @Test
    @DisplayName("SQL natif : topCreditors (GROUP BY + HAVING + LIMIT)")
    void topCreditors() {
        List<Object[]> top = repository.topCreditors(1, 10);
        assertThat(top).isNotEmpty();
        // Le premier bénéficiaire est "Beneficiaire A" (300.00 cumulés).
        assertThat((String) top.get(0)[0]).isEqualTo("Beneficiaire A");
    }
}
