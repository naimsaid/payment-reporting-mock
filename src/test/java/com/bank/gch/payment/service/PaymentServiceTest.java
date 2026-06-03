package com.bank.gch.payment.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.bank.gch.payment.domain.Payment;
import com.bank.gch.payment.domain.PaymentChannel;
import com.bank.gch.payment.domain.PaymentStatus;
import com.bank.gch.payment.dto.PaymentRequest;
import com.bank.gch.payment.exception.DuplicateReferenceException;
import com.bank.gch.payment.messaging.PaymentEventProducer;
import com.bank.gch.payment.patterns.observer.PaymentStatusSubject;
import com.bank.gch.payment.patterns.routing.CardRoutingStrategy;
import com.bank.gch.payment.patterns.routing.RoutingStrategyFactory;
import com.bank.gch.payment.patterns.routing.SepaRoutingStrategy;
import com.bank.gch.payment.patterns.routing.SwiftRoutingStrategy;
import com.bank.gch.payment.repository.PaymentRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Tests unitaires "purs" du {@link PaymentService} avec <b>Mockito</b>.
 *
 * <p>On isole la logique métier : le repository, l'observateur et le producteur
 * JMS sont des mocks. Pas de base, pas de broker, pas de contexte Spring → tests
 * rapides et déterministes. La fabrique de stratégies est, elle, réelle (objets
 * simples) pour vérifier le vrai comportement de routage.</p>
 */
@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    @Mock
    private PaymentRepository paymentRepository;
    @Mock
    private PaymentStatusSubject statusSubject;
    @Mock
    private PaymentEventProducer eventProducer;

    private PaymentService paymentService;

    @BeforeEach
    void setUp() {
        // Fabrique réelle avec les 3 stratégies de routage.
        RoutingStrategyFactory factory = new RoutingStrategyFactory(List.of(
                new SepaRoutingStrategy(), new SwiftRoutingStrategy(), new CardRoutingStrategy()));
        paymentService = new PaymentService(paymentRepository, factory, statusSubject, eventProducer);
    }

    private PaymentRequest request(String ref, String currency, PaymentChannel channel) {
        return new PaymentRequest(ref, "Donneur", "Beneficiaire",
                new BigDecimal("100.00"), currency, channel);
    }

    @Test
    @DisplayName("create : enregistre un paiement RECEIVED et publie l'événement")
    void create_shouldPersistAndPublish() {
        when(paymentRepository.existsByReference("PAY-1")).thenReturn(false);
        when(paymentRepository.save(any(Payment.class))).thenAnswer(inv -> inv.getArgument(0));

        Payment result = paymentService.create(request("PAY-1", "EUR", PaymentChannel.SEPA));

        assertThat(result.getStatus()).isEqualTo(PaymentStatus.RECEIVED);
        assertThat(result.getEvents()).hasSize(1);
        verify(paymentRepository).save(any(Payment.class));
        verify(eventProducer).publish(any());
    }

    @Test
    @DisplayName("create : lève une exception si la référence existe déjà")
    void create_shouldRejectDuplicate() {
        when(paymentRepository.existsByReference("DUP")).thenReturn(true);

        assertThatThrownBy(() -> paymentService.create(request("DUP", "EUR", PaymentChannel.SEPA)))
                .isInstanceOf(DuplicateReferenceException.class);

        verify(paymentRepository, never()).save(any());
    }

    @Test
    @DisplayName("process : un virement SEPA en EUR est exécuté (SETTLED)")
    void process_sepaEur_shouldSettle() {
        Payment payment = new Payment("PAY-2", "D", "C", new BigDecimal("100.00"), "EUR", PaymentChannel.SEPA);
        when(paymentRepository.findByReference("PAY-2")).thenReturn(Optional.of(payment));

        Payment result = paymentService.process("PAY-2");

        assertThat(result.getStatus()).isEqualTo(PaymentStatus.SETTLED);
        // RECEIVED implicite + VALIDATED + ROUTED + SETTLED = au moins 3 transitions notifiées.
        verify(statusSubject, org.mockito.Mockito.atLeast(3))
                .notifyStatusChanged(any(), any(), any());
    }

    @Test
    @DisplayName("process : un SEPA en devise non EUR est rejeté (REJECTED)")
    void process_sepaNonEur_shouldReject() {
        Payment payment = new Payment("PAY-3", "D", "C", new BigDecimal("100.00"), "USD", PaymentChannel.SEPA);
        when(paymentRepository.findByReference("PAY-3")).thenReturn(Optional.of(payment));

        Payment result = paymentService.process("PAY-3");

        assertThat(result.getStatus()).isEqualTo(PaymentStatus.REJECTED);
    }

    @Test
    @DisplayName("process : la résilience JMS — un échec de publication n'interrompt pas le flux")
    void process_shouldNotFailWhenJmsThrows() {
        Payment payment = new Payment("PAY-4", "D", "C", new BigDecimal("100.00"), "EUR", PaymentChannel.SWIFT);
        when(paymentRepository.findByReference("PAY-4")).thenReturn(Optional.of(payment));
        org.mockito.Mockito.doThrow(new RuntimeException("broker KO")).when(eventProducer).publish(any());

        Payment result = paymentService.process("PAY-4");

        assertThat(result.getStatus()).isEqualTo(PaymentStatus.SETTLED);
        verify(eventProducer, org.mockito.Mockito.atLeastOnce()).publish(any());
    }
}
