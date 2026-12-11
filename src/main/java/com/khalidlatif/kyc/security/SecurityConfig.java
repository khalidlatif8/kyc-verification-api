package com.khalidlatif.kyc.security;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.List;
/**
 * Demo API-key security: clients send X-API-Key, the identity provider sends
 * X-Webhook-Secret. In production this would be OAuth2/JWT plus signed webhooks.
 */
@Configuration
public class SecurityConfig {
    @Value("${kyc.api-key}") private String apiKey;
    @Value("${kyc.webhook-secret}") private String webhookSecret;
    @Bean
    SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        return http
            .csrf(csrf -> csrf.disable())
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(a -> a
                .requestMatchers("/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**", "/actuator/health", "/actuator/info").permitAll()
                .anyRequest().authenticated())
            .addFilterBefore(new ApiKeyFilter(apiKey, webhookSecret), UsernamePasswordAuthenticationFilter.class)
            .build();
    }
    static class ApiKeyFilter extends OncePerRequestFilter {
        private final String apiKey; private final String webhookSecret;
        ApiKeyFilter(String apiKey, String webhookSecret) { this.apiKey = apiKey; this.webhookSecret = webhookSecret; }
        @Override
        protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
                throws ServletException, IOException {
            boolean webhook = req.getRequestURI().startsWith("/api/webhooks/");
            String provided = webhook ? req.getHeader("X-Webhook-Secret") : req.getHeader("X-API-Key");
            String expected = webhook ? webhookSecret : apiKey;
            if (provided != null && MessageDigest.isEqual(
                    provided.getBytes(StandardCharsets.UTF_8), expected.getBytes(StandardCharsets.UTF_8))) {
                var auth = new UsernamePasswordAuthenticationToken("api-client", null,
                    List.of(new SimpleGrantedAuthority(webhook ? "ROLE_WEBHOOK" : "ROLE_API")));
                SecurityContextHolder.getContext().setAuthentication(auth);
            }
            chain.doFilter(req, res);
        }
    }
}
