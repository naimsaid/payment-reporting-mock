package com.bank.gch.payment.web;

import com.bank.gch.payment.batch.BatchConfig;
import java.util.Map;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * API REST pour déclencher le job d'import batch (réservé ADMIN).
 *
 * <p>Le {@link JobLauncher} lance le {@link Job} de façon paramétrée. Le
 * paramètre {@code timestamp} rend chaque exécution unique (Spring Batch refuse
 * de relancer un job déjà terminé avec exactement les mêmes paramètres).</p>
 */
@RestController
@RequestMapping("/api/batch")
public class BatchController {

    private final JobLauncher jobLauncher;
    private final Job paymentImportJob;

    public BatchController(JobLauncher jobLauncher, Job paymentImportJob) {
        this.jobLauncher = jobLauncher;
        this.paymentImportJob = paymentImportJob;
    }

    @PostMapping("/import")
    public Map<String, Object> importFile(@RequestParam String inputFile) throws Exception {
        JobParameters params = new JobParametersBuilder()
                .addString("inputFile", inputFile)
                .addLong("timestamp", System.currentTimeMillis())
                .toJobParameters();

        var execution = jobLauncher.run(paymentImportJob, params);

        return Map.of(
                "job", BatchConfig.IMPORT_JOB,
                "status", execution.getStatus().toString(),
                "readCount", execution.getStepExecutions().stream()
                        .mapToInt(se -> (int) se.getReadCount()).sum(),
                "writeCount", execution.getStepExecutions().stream()
                        .mapToInt(se -> (int) se.getWriteCount()).sum());
    }
}
