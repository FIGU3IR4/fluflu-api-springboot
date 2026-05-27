package com.fluflu.pet.config.security;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Configuração central do Spring Security.
 * Usamos JWT (stateless), então sessões HTTP são desabilitadas.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity  // Habilita @PreAuthorize nos controllers
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthFilter jwtAuthFilter;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            // Desabilita CSRF (não necessário em APIs stateless com JWT)
            .csrf(csrf -> csrf.disable())

            // Configura autorização por rotas
            .authorizeHttpRequests(auth -> auth
                // Endpoints públicos (login e cadastro)
                .requestMatchers("/auth/**").permitAll()
                .requestMatchers("/donos/cadastro").permitAll()
                .requestMatchers("/clinicas/cadastro").permitAll()

                // Apenas donos podem criar agendamentos e pedidos
                .requestMatchers("/agendamentos/**").hasRole("DONO")
                .requestMatchers("/pedidos/**").hasRole("DONO")

                // Apenas clínicas podem gerenciar veterinários, serviços e produtos
                .requestMatchers("/clinicas/*/veterinarios/**").hasRole("CLINICA")
                .requestMatchers("/clinicas/*/servicos/**").hasRole("CLINICA")
                .requestMatchers("/clinicas/*/produtos/**").hasRole("CLINICA")

                // Qualquer outra rota exige autenticação
                .anyRequest().authenticated()
            )

            // Stateless: nenhuma sessão é criada ou utilizada
            .sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )

            // Registra nosso filtro JWT antes do filtro padrão de autenticação
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /**
     * Bean do encoder de senhas — BCrypt com fator de custo padrão (10).
     * Usado tanto no cadastro quanto na validação de login.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
