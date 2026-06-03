package com.bank.gch.payment.dto;

import com.bank.gch.payment.domain.PaymentChannel;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import java.math.BigDecimal;

/**
 * Donnée d'entrée pour créer un paiement via l'API REST.
 *
 * <p>Un {@code record} Java (depuis Java 16) est parfait pour un DTO immuable :
 * il génère automatiquement constructeur, accesseurs, {@code equals}/{@code hashCode}/{@code toString}.</p>
 *
 * <p>Les annotations Jakarta Bean Validation ({@code @NotBlank}, {@code @Pattern}...)
 * sont déclenchées par {@code @Valid} dans le controller : la validation est ainsi
 * déclarative et centralisée, sans code conditionnel répétitif.</p>
 */
public record PaymentRequest(

        @NotBlank(message = "La référence est obligatoire")
        String reference,

        @NotBlank(message = "Le donneur d'ordre est obligatoire")
        String debtorName,

        @NotBlank(message = "Le bénéficiaire est obligatoire")
        String creditorName,

        @NotNull(message = "Le montant est obligatoire")
        @DecimalMin(value = "0.01", message = "Le montant doit être strictement positif")
        BigDecimal amount,

        @NotBlank
        @Pattern(regexp = "[A-Z]{3}", message = "La devise doit être un code ISO-4217 (ex: EUR)")
        String currency,

        @NotNull(message = "Le canal de paiement est obligatoire")
        PaymentChannel channel
) {
}
