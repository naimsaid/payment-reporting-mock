package com.bank.gch.payment.web;

import com.bank.gch.payment.dto.ChannelStatusReportView;
import com.bank.gch.payment.dto.DailyVolumeView;
import com.bank.gch.payment.dto.StatusCountView;
import com.bank.gch.payment.service.ReportingService;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * API REST de reporting (réservée au rôle ADMIN via {@code SecurityConfig}).
 *
 * <p>Expose les vues agrégées calculées par des requêtes SQL/JPQL.</p>
 */
@RestController
@RequestMapping("/api/reports")
public class ReportingController {

    private final ReportingService reportingService;

    public ReportingController(ReportingService reportingService) {
        this.reportingService = reportingService;
    }

    @GetMapping("/status-count")
    public List<StatusCountView> statusCount() {
        return reportingService.countByStatus();
    }

    @GetMapping("/status-distribution")
    public Map<String, Long> statusDistribution() {
        return reportingService.statusDistribution();
    }

    @GetMapping("/channel-status")
    public List<ChannelStatusReportView> channelStatus() {
        return reportingService.reportByChannelAndStatus();
    }

    @GetMapping("/daily-volume")
    public List<DailyVolumeView> dailyVolume() {
        return reportingService.dailyVolume();
    }
}
