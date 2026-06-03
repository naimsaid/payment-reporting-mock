package com.bank.gch.payment.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Configuration <b>Spring Security</b>.
 *
 * <p>Concepts illustrés :</p>
 * <ul>
 *   <li><b>Authentification</b> HTTP Basic (simple pour une API mock).</li>
 *   <li><b>Autorisation</b> par rôle : le reporting est réservé aux ADMIN.</li>
 *   <li><b>Encodage</b> des mots de passe avec BCrypt (jamais en clair).</li>
 *   <li>API <b>stateless</b> : pas de session HTTP, CSRF désactivé (adapté au REST).</li>
 * </ul>
 *
 * <p>Comptes de démonstration : {@code user/user} (ROLE_USER) et
 * {@code admin/admin} (ROLE_ADMIN).</p>
 */
@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // API REST sans état : on désactive CSRF et la création de session.
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        // Les flux réactifs de démonstration sont publics.
                        .requestMatchers("/api/reactive/**").permitAll()
                        // Le reporting agrégé est réservé aux administrateurs.
                        .requestMatchers("/api/reports/**").hasRole("ADMIN")
                        // La création/traitement de paiements nécessite au moins ROLE_USER.
                        .requestMatchers(HttpMethod.POST, "/api/payments/**").hasAnyRole("USER", "ADMIN")
                        .requestMatchers("/api/payments/**").hasAnyRole("USER", "ADMIN")
                        // Le lancement de batch est réservé aux administrateurs.
                        .requestMatchers("/api/batch/**").hasRole("ADMIN")
                        .anyRequest().authenticated())
                .httpBasic(org.springframework.security.config.Customizer.withDefaults());
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public InMemoryUserDetailsManager userDetailsService(PasswordEncoder encoder) {
        UserDetails user = User.withUsername("user")
                .password(encoder.encode("user"))
                .roles("USER")
                .build();
        UserDetails admin = User.withUsername("admin")
                .password(encoder.encode("admin"))
                .roles("ADMIN")
                .build();
        return new InMemoryUserDetailsManager(user, admin);
    }
}
