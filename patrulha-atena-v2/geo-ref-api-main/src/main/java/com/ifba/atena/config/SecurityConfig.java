package com.ifba.atena.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthFilter jwtAuthFilter;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .cors(Customizer.withDefaults())
            .csrf(csrf -> csrf.disable())
            .headers(headers -> headers.frameOptions(frame -> frame.disable()))
            .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/auth/**", "/h2-console/**").permitAll()
                // A tela da assistida recebe apenas posições operacionais das viaturas.
                .requestMatchers(HttpMethod.GET, "/api/viaturas/posicoes").hasAnyRole("AGENTE", "VITIMA")
                .requestMatchers(HttpMethod.GET, "/api/agressores/vitima/**").authenticated()
                .requestMatchers("/api/agressores/**").hasRole("AGENTE")
                // Rotas de gestão e atualização de posição exclusivas de agentes.
                .requestMatchers("/api/viaturas/**", "/api/relatorios/**", "/api/auditoria/**").hasRole("AGENTE")
                .requestMatchers(HttpMethod.POST, "/api/medidas/**").hasRole("AGENTE")
                .requestMatchers(HttpMethod.PATCH, "/api/ocorrencias/**").hasRole("AGENTE")
                // Rotas acessiveis por ambos os perfis autenticados
                .requestMatchers("/api/**").authenticated()
                .anyRequest().permitAll()
            )
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
