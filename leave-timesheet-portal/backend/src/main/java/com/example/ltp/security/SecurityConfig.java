package com.example.ltp.security;

import java.util.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.*;

@Configuration
public class SecurityConfig {

  @Bean
  SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
    http
      .csrf(csrf -> csrf.disable())
      .cors(Customizer.withDefaults())
      .authorizeHttpRequests(auth -> auth
        .requestMatchers("/swagger-ui/**", "/v3/api-docs/**").permitAll()

        // Leave
        .requestMatchers(HttpMethod.POST, "/api/leaves").hasRole("EMPLOYEE")
        .requestMatchers(HttpMethod.GET, "/api/leaves/my").hasRole("EMPLOYEE")
        .requestMatchers(HttpMethod.GET, "/api/leaves/pending").hasRole("MANAGER")
        .requestMatchers(HttpMethod.POST, "/api/leaves/*/decision").hasRole("MANAGER")
        .requestMatchers(HttpMethod.GET, "/api/leaves").hasAnyRole("HR", "MANAGER")

        // Timesheet
        .requestMatchers(HttpMethod.POST, "/api/timesheets").hasRole("EMPLOYEE")
        .requestMatchers(HttpMethod.GET, "/api/timesheets/my").hasRole("EMPLOYEE")
        .requestMatchers(HttpMethod.GET, "/api/timesheets/pending").hasRole("MANAGER")
        .requestMatchers(HttpMethod.POST, "/api/timesheets/*/decision").hasRole("MANAGER")

        .anyRequest().authenticated()
      )
      .oauth2ResourceServer(oauth2 -> oauth2
        .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter()))
      );

    return http.build();
  }

  @Bean
  JwtAuthenticationConverter jwtAuthenticationConverter() {
    JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
    converter.setJwtGrantedAuthoritiesConverter(jwt -> {
      Map<String, Object> realmAccess = jwt.getClaim("realm_access");
      if (realmAccess == null) return List.of();

      Object rolesObj = realmAccess.get("roles");
      if (!(rolesObj instanceof Collection<?> roles)) return List.of();

      List<SimpleGrantedAuthority> authorities = new ArrayList<>();
      for (Object r : roles) authorities.add(new SimpleGrantedAuthority("ROLE_" + r));
      return authorities;
    });
    return converter;
  }

  @Bean
  CorsConfigurationSource corsConfigurationSource() {
    CorsConfiguration cfg = new CorsConfiguration();
    cfg.setAllowedOrigins(List.of("http://localhost:5174"));
    cfg.setAllowedMethods(List.of("GET","POST","PUT","PATCH","DELETE","OPTIONS"));
    cfg.setAllowedHeaders(List.of("Authorization","Content-Type"));
    cfg.setAllowCredentials(true);

    UrlBasedCorsConfigurationSource src = new UrlBasedCorsConfigurationSource();
    src.registerCorsConfiguration("/**", cfg);
    return src;
  }
}
