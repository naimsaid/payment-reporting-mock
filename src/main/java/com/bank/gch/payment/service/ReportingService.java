package com.bank.gch.payment.service;

import com.bank.gch.payment.dto.ChannelStatusReportView;
import com.bank.gch.payment.dto.DailyVolumeView;
import com.bank.gch.payment.dto.StatusCountView;
import com.bank.gch.payment.repository.PaymentRepository;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service de reporting : expose des vues agrégées à partir des requêtes SQL
 * du {@link PaymentRepository}.
 *
 * <p>{@code @Transactional(readOnly = true)} : optimisation pour des opérations
 * de lecture seule (pas de flush/dirty-checking inutile).</p>
 */
@Service
@Transactional(readOnly = true)
public class ReportingService {

    private final PaymentRepository paymentRepository;

    public ReportingService(PaymentRepository paymentRepository) {
        this.paymentRepository = paymentRepository;
    }

    public List<StatusCountView> countByStatus() {
        return paymentRepository.countByStatus();
    }

    public List<ChannelStatusReportView> reportByChannelAndStatus() {
        return paymentRepository.reportByChannelAndStatus();
    }

    public List<DailyVolumeView> dailyVolume() {
        return paymentRepository.dailyVolume();
    }

    public BigDecimal totalSettledBetween(Instant from, Instant to) {
        return paymentRepository.totalSettledAmountBetween(from, to);
    }

    /**
     * Exemple de post-traitement en Java (Stream API) des résultats SQL :
     * transforme la liste de projections en une Map statut -> nombre.
     */
    public Map<String, Long> statusDistribution() {
        return paymentRepository.countByStatus().stream()
                .collect(Collectors.toMap(StatusCountView::getStatus, StatusCountView::getCount));
    }
}
