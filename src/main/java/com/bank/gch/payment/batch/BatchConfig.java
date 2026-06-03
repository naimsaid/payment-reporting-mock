package com.bank.gch.payment.batch;

import com.bank.gch.payment.domain.Payment;
import com.bank.gch.payment.repository.PaymentRepository;
import java.math.BigDecimal;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.ItemWriter;
import org.springframework.batch.item.file.FlatFileItemReader;
import org.springframework.batch.item.file.builder.FlatFileItemReaderBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.FileSystemResource;
import org.springframework.transaction.PlatformTransactionManager;

/**
 * Configuration <b>Spring Batch</b> du job d'import de paiements (flux CFT).
 *
 * <p>Architecture batch illustrée :</p>
 * <ul>
 *   <li><b>ItemReader</b> : lit le fichier CSV ligne par ligne ({@link FlatFileItemReader}).</li>
 *   <li><b>ItemProcessor</b> : transforme/valide chaque ligne ({@link PaymentItemProcessor}).</li>
 *   <li><b>ItemWriter</b> : persiste les paiements par paquets (chunk).</li>
 * </ul>
 *
 * <p>Le traitement par <b>chunk</b> (ici 5) : on lit/transforme 5 éléments puis
 * on écrit le lot dans une transaction. C'est le modèle robuste de Spring Batch
 * pour traiter de gros volumes avec reprise sur erreur.</p>
 *
 * <p>Le {@code JobRepository} et le {@code JobLauncher} sont auto-configurés par
 * Spring Boot (tables de métadonnées créées dans H2/PostgreSQL).</p>
 */
@Configuration
public class BatchConfig {

    /** Nom logique du job, réutilisé pour le lancer manuellement. */
    public static final String IMPORT_JOB = "paymentImportJob";

    /**
     * Lecteur de fichier plat, paramétré par le job parameter {@code inputFile}.
     *
     * <p>{@code @StepScope} : le bean est (re)créé à chaque exécution de step, ce
     * qui permet d'injecter dynamiquement le chemin du fichier via SpEL.</p>
     */
    @Bean
    @StepScope
    public FlatFileItemReader<PaymentCsvLine> paymentReader(
            @Value("#{jobParameters['inputFile']}") String inputFile) {
        return new FlatFileItemReaderBuilder<PaymentCsvLine>()
                .name("paymentReader")
                .resource(new FileSystemResource(inputFile))
                .linesToSkip(1) // ignore la ligne d'en-tête
                .delimited()
                .delimiter(";")
                .names("reference", "debtorName", "creditorName", "amount", "currency", "channel")
                // Mapping FieldSet -> record : on convertit explicitement les types.
                .fieldSetMapper(fs -> new PaymentCsvLine(
                        fs.readString("reference"),
                        fs.readString("debtorName"),
                        fs.readString("creditorName"),
                        new BigDecimal(fs.readString("amount").trim()),
                        fs.readString("currency"),
                        fs.readString("channel")))
                .build();
    }

    @Bean
    public PaymentItemProcessor paymentProcessor() {
        return new PaymentItemProcessor();
    }

    /**
     * Writer : enregistre le lot de paiements via le repository JPA.
     * On ignore les références déjà présentes (idempotence basique d'un rejeu).
     */
    @Bean
    public ItemWriter<Payment> paymentWriter(PaymentRepository repository) {
        return chunk -> {
            for (Payment payment : chunk) {
                if (!repository.existsByReference(payment.getReference())) {
                    repository.save(payment);
                }
            }
        };
    }

    @Bean
    public Step importStep(JobRepository jobRepository,
                           PlatformTransactionManager transactionManager,
                           FlatFileItemReader<PaymentCsvLine> paymentReader,
                           PaymentItemProcessor paymentProcessor,
                           ItemWriter<Payment> paymentWriter) {
        return new StepBuilder("importStep", jobRepository)
                .<PaymentCsvLine, Payment>chunk(5, transactionManager)
                .reader(paymentReader)
                .processor(paymentProcessor)
                .writer(paymentWriter)
                .build();
    }

    @Bean
    public Job paymentImportJob(JobRepository jobRepository, Step importStep) {
        return new JobBuilder(IMPORT_JOB, jobRepository)
                .start(importStep)
                .build();
    }
}
