package com.bank.gch.payment.batch;

import com.bank.gch.payment.domain.Payment;
import com.bank.gch.payment.domain.PaymentChannel;
import com.bank.gch.payment.domain.PaymentStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;

/**
 * {@code ItemProcessor} du job d'import : transforme une ligne CSV en entité
 * {@link Payment}, en appliquant validation et règles métier.
 *
 * <p>Retourner {@code null} indique à Spring Batch de <b>filtrer</b> l'élément
 * (ligne ignorée, ex: canal inconnu) sans faire échouer tout le lot.</p>
 */
public class PaymentItemProcessor implements ItemProcessor<PaymentCsvLine, Payment> {

    private static final Logger log = LoggerFactory.getLogger(PaymentItemProcessor.class);

    @Override
    public Payment process(PaymentCsvLine line) {
        // Filtrage : on ignore les lignes au montant invalide.
        if (line.amount() == null || line.amount().signum() <= 0) {
            log.warn("Ligne ignorée (montant invalide) : {}", line.reference());
            return null;
        }

        PaymentChannel channel;
        try {
            channel = PaymentChannel.valueOf(line.channel().trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            log.warn("Ligne ignorée (canal inconnu '{}') : {}", line.channel(), line.reference());
            return null;
        }

        Payment payment = new Payment(
                line.reference().trim(),
                line.debtorName().trim(),
                line.creditorName().trim(),
                line.amount(),
                line.currency().trim().toUpperCase(),
                channel);
        payment.addEvent(PaymentStatus.RECEIVED, "Importé via batch CFT");
        return payment;
    }
}
