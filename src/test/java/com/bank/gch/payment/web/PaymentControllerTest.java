package com.bank.gch.payment.web;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.bank.gch.payment.config.SecurityConfig;
import com.bank.gch.payment.domain.Payment;
import com.bank.gch.payment.domain.PaymentChannel;
import com.bank.gch.payment.dto.PaymentRequest;
import com.bank.gch.payment.service.PaymentService;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Tests de la couche web avec {@code @WebMvcTest} (tranche MVC isolée).
 *
 * <p>On charge uniquement le controller + la config de sécurité + le
 * gestionnaire d'exceptions. Le service est un mock ({@code @MockBean}).
 * {@code spring-security-test} permet de simuler un utilisateur authentifié.</p>
 */
@WebMvcTest(PaymentController.class)
@Import(SecurityConfig.class)
class PaymentControllerTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private PaymentService paymentService;

    private Payment samplePayment() {
        Payment p = new Payment("PAY-1", "Donneur", "Beneficiaire",
                new BigDecimal("100.00"), "EUR", PaymentChannel.SEPA);
        p.addEvent(com.bank.gch.payment.domain.PaymentStatus.RECEIVED, "reçu");
        return p;
    }

    @Test
    @DisplayName("POST /api/payments : 201 pour un utilisateur authentifié")
    void create_authenticated_returns201() throws Exception {
        when(paymentService.create(any())).thenReturn(samplePayment());
        PaymentRequest body = new PaymentRequest("PAY-1", "Donneur", "Beneficiaire",
                new BigDecimal("100.00"), "EUR", PaymentChannel.SEPA);

        mockMvc.perform(post("/api/payments")
                        .with(user("user").roles("USER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.reference").value("PAY-1"))
                .andExpect(jsonPath("$.status").value("RECEIVED"));
    }

    @Test
    @DisplayName("POST /api/payments : 401 sans authentification")
    void create_unauthenticated_returns401() throws Exception {
        PaymentRequest body = new PaymentRequest("PAY-1", "Donneur", "Beneficiaire",
                new BigDecimal("100.00"), "EUR", PaymentChannel.SEPA);

        mockMvc.perform(post("/api/payments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("POST /api/payments : 400 si le corps est invalide (validation)")
    void create_invalidBody_returns400() throws Exception {
        // Référence vide + montant négatif + devise invalide -> Bean Validation KO.
        PaymentRequest body = new PaymentRequest("", "Donneur", "Beneficiaire",
                new BigDecimal("-5"), "euro", PaymentChannel.SEPA);

        mockMvc.perform(post("/api/payments")
                        .with(user("user").roles("USER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors").exists());
    }

    @Test
    @DisplayName("GET /api/payments/{ref} : 200 et renvoie le paiement")
    void getByReference_returns200() throws Exception {
        when(paymentService.getByReference("PAY-1")).thenReturn(samplePayment());

        mockMvc.perform(get("/api/payments/PAY-1").with(user("user").roles("USER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reference").value("PAY-1"));
    }
}
