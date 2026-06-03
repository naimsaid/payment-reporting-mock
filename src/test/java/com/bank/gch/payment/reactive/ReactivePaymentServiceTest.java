package com.bank.gch.payment.reactive;

import static org.mockito.Mockito.when;

import com.bank.gch.payment.domain.Payment;
import com.bank.gch.payment.domain.PaymentChannel;
import com.bank.gch.payment.domain.PaymentStatus;
import com.bank.gch.payment.repository.PaymentRepository;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.test.StepVerifier;

/**
 * Tests de la couche réactive avec <b>StepVerifier</b> (reactor-test).
 *
 * <p>StepVerifier s'abonne au flux et permet d'exprimer des assertions
 * séquentielles : nombre d'éléments, valeurs, complétion, erreurs.</p>
 */
@ExtendWith(MockitoExtension.class)
class ReactivePaymentServiceTest {

    @Mock
    private PaymentRepository paymentRepository;

    private Payment payment(String ref, String amount) {
        return new Payment(ref, "D", "C", new BigDecimal(amount), "EUR", PaymentChannel.SEPA);
    }

    @Test
    @DisplayName("streamByStatus : émet un élément par paiement puis complète")
    void streamByStatus_emitsAll() {
        when(paymentRepository.findByStatus(PaymentStatus.RECEIVED))
                .thenReturn(List.of(payment("R1", "10.00"), payment("R2", "20.00")));

        ReactivePaymentService service = new ReactivePaymentService(paymentRepository);

        StepVerifier.create(service.streamByStatus(PaymentStatus.RECEIVED))
                .expectNextCount(2)
                .verifyComplete();
    }

    @Test
    @DisplayName("totalAmountByStatus : réduit le flux en une somme")
    void totalAmountByStatus_sums() {
        when(paymentRepository.findByStatus(PaymentStatus.SETTLED))
                .thenReturn(List.of(payment("R1", "10.00"), payment("R2", "20.50")));

        ReactivePaymentService service = new ReactivePaymentService(paymentRepository);

        StepVerifier.create(service.totalAmountByStatus(PaymentStatus.SETTLED))
                .expectNext(new BigDecimal("30.50"))
                .verifyComplete();
    }
}
