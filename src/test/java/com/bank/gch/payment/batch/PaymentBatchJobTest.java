package com.bank.gch.payment.batch;

import static org.assertj.core.api.Assertions.assertThat;

import com.bank.gch.payment.repository.PaymentRepository;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.test.JobLauncherTestUtils;
import org.springframework.batch.test.context.SpringBatchTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * Test d'intégration du job Spring Batch d'import de paiements.
 *
 * <p>{@code @SpringBatchTest} fournit {@link JobLauncherTestUtils} pour lancer le
 * job. On vérifie le statut d'exécution, les compteurs de lecture/écriture et
 * que le filtrage (montant invalide, canal inconnu) fonctionne.</p>
 */
@SpringBootTest
@SpringBatchTest
@ActiveProfiles("test")
class PaymentBatchJobTest {

    @Autowired
    private JobLauncherTestUtils jobLauncherTestUtils;
    @Autowired
    private PaymentRepository paymentRepository;

    @Test
    @DisplayName("Le job importe les lignes valides et filtre les invalides")
    void importJob_processesValidLinesOnly(@TempDir Path tempDir) throws Exception {
        Path csv = tempDir.resolve("payments.csv");
        Files.writeString(csv, """
                reference;debtorName;creditorName;amount;currency;channel
                T1;Donneur;Benef;100.00;EUR;SEPA
                T2;Donneur;Benef;200.00;USD;SWIFT
                T3;Donneur;Benef;50.00;EUR;CARD
                T4;Donneur;Benef;-5.00;EUR;SEPA
                T5;Donneur;Benef;75.00;EUR;CHEQUE
                """);

        JobParameters params = new JobParametersBuilder()
                .addString("inputFile", csv.toString())
                .addLong("timestamp", System.currentTimeMillis())
                .toJobParameters();

        JobExecution execution = jobLauncherTestUtils.launchJob(params);

        assertThat(execution.getStatus()).isEqualTo(BatchStatus.COMPLETED);
        // 5 lignes lues, 2 filtrées (montant négatif + canal inconnu) -> 3 écrites.
        assertThat(paymentRepository.count()).isEqualTo(3);
        assertThat(paymentRepository.findByReference("T1")).isPresent();
        assertThat(paymentRepository.findByReference("T4")).isEmpty();
        assertThat(paymentRepository.findByReference("T5")).isEmpty();
    }
}
