package com.spotify.automation.config;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.oauth2.core.endpoint.OAuth2AuthorizationRequest;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.security.oauth2.client.web.AuthorizationRequestRepository;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.IOException;
import java.util.Base64;
import java.util.List;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Value("${app.cors.allowed-origins}")
    private String allowedOrigins;

    @Value("${app.frontend-url}")
    private String frontendUrl;

    private static final String OAUTH2_COOKIE_NAME = "oauth2_auth_request";

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/auth/**", "/login/**", "/oauth2/**", "/h2-console/**").permitAll()
                .anyRequest().authenticated()
            )
            .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()))
            .oauth2Login(oauth2 -> oauth2
                .authorizationEndpoint(ep -> ep
                    .authorizationRequestRepository(cookieAuthorizationRequestRepository())
                )
                .redirectionEndpoint(ep -> ep
                    .baseUri("/login/oauth2/code/*")
                )
                .successHandler(authenticationSuccessHandler())
            )
            .logout(logout -> logout
                .logoutUrl("/api/auth/logout")
                .logoutSuccessUrl(frontendUrl)
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID", OAUTH2_COOKIE_NAME)
            );

        return http.build();
    }

    @Bean
    public AuthorizationRequestRepository<OAuth2AuthorizationRequest> cookieAuthorizationRequestRepository() {
        return new AuthorizationRequestRepository<>() {

            @Override
            public OAuth2AuthorizationRequest loadAuthorizationRequest(HttpServletRequest request) {
                return getCookieValue(request, OAUTH2_COOKIE_NAME)
                        .map(this::deserialize)
                        .orElse(null);
            }

            @Override
            public void saveAuthorizationRequest(OAuth2AuthorizationRequest authorizationRequest,
                                                  HttpServletRequest request, HttpServletResponse response) {
                if (authorizationRequest == null) {
                    deleteCookie(response);
                    return;
                }
                // Use raw Set-Cookie header to explicitly set SameSite=Lax
                // The Jakarta Cookie API does not support the SameSite attribute
                String cookieValue = String.format(
                    "%s=%s; Path=/; HttpOnly; Max-Age=180; SameSite=Lax",
                    OAUTH2_COOKIE_NAME, serialize(authorizationRequest));
                response.addHeader("Set-Cookie", cookieValue);
            }

            @Override
            public OAuth2AuthorizationRequest removeAuthorizationRequest(HttpServletRequest request,
                                                                          HttpServletResponse response) {
                OAuth2AuthorizationRequest req = loadAuthorizationRequest(request);
                deleteCookie(response);
                return req;
            }

            private String serialize(OAuth2AuthorizationRequest req) {
                try (ByteArrayOutputStream baos = new ByteArrayOutputStream();
                     ObjectOutputStream oos = new ObjectOutputStream(baos)) {
                    oos.writeObject(req);
                    return Base64.getUrlEncoder().encodeToString(baos.toByteArray());
                } catch (IOException e) {
                    throw new IllegalStateException("Failed to serialize OAuth2AuthorizationRequest", e);
                }
            }

            private OAuth2AuthorizationRequest deserialize(String value) {
                try (ObjectInputStream ois = new ObjectInputStream(
                        new ByteArrayInputStream(Base64.getUrlDecoder().decode(value)))) {
                    return (OAuth2AuthorizationRequest) ois.readObject();
                } catch (IOException | ClassNotFoundException e) {
                    throw new IllegalStateException("Failed to deserialize OAuth2AuthorizationRequest", e);
                }
            }

            private java.util.Optional<String> getCookieValue(HttpServletRequest request, String name) {
                if (request.getCookies() == null) return java.util.Optional.empty();
                for (Cookie c : request.getCookies()) {
                    if (name.equals(c.getName())) return java.util.Optional.of(c.getValue());
                }
                return java.util.Optional.empty();
            }

            private void deleteCookie(HttpServletResponse response) {
                String cookieValue = String.format(
                    "%s=; Path=/; HttpOnly; Max-Age=0; SameSite=Lax",
                    OAUTH2_COOKIE_NAME);
                response.addHeader("Set-Cookie", cookieValue);
            }
        };
    }

    @Bean
    public AuthenticationSuccessHandler authenticationSuccessHandler() {
        return (request, response, authentication) -> {
            response.sendRedirect(frontendUrl + "/dashboard");
        };
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of(allowedOrigins));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}
