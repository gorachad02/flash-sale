package com.ecommerce.sale.config;

import java.util.Collection;
import java.util.List;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
class SecurityConfig {

    private static final String[] endpoints = {
            "/api/v1/order/**",
            "/api/v1/cart/**"
    };

    @Bean
    JwtAuthenticationConverter jwtAuthenticationConverter() {
        final JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(this::mapAuthorities);
        return converter;
    }


    private List<GrantedAuthority> mapAuthorities(final Jwt jwt) {

        var realmAccess = jwt.getClaimAsMap("realm_access");

        if (realmAccess == null)
            return List.of();

        var roles = realmAccess.get("roles");

        if (!(roles instanceof Collection<?> roleCollection))
            return List.of();

        return roleCollection.stream()
                             .filter(String.class::isInstance)
                             .map(String.class::cast)
                             .map(role -> (GrantedAuthority) new SimpleGrantedAuthority(role))
                             .toList();
    }

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http.csrf(AbstractHttpConfigurer::disable)
                   .authorizeHttpRequests(auth -> auth
                           .requestMatchers(HttpMethod.GET,"/api/v1/flashsale/**").permitAll()
                           .requestMatchers(HttpMethod.GET,endpoints).authenticated()
                           .requestMatchers(HttpMethod.POST,endpoints).authenticated()
                           .requestMatchers(HttpMethod.POST,"/api/v1/payment/**").authenticated()
                           .anyRequest().hasAuthority("ROLE_ADMIN"))
                   .oauth2ResourceServer(oauth2 -> oauth2.jwt(Customizer.withDefaults()))
                .build();
    }
}
