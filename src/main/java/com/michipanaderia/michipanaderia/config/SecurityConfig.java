package com.michipanaderia.michipanaderia.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.michipanaderia.michipanaderia.security.JwtAuthFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private static final String ADMIN = "ROLE_ADMIN";
    private static final String VENDEDOR = "ROLE_VENDEDOR";
    private static final String CLIENTE = "ROLE_CLIENTE";

    @Autowired
    private JwtAuthFilter jwtAuthFilter;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .cors(Customizer.withDefaults())
                .csrf(csrf -> csrf.disable())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(e -> e.authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers("/actuator/health", "/actuator/health/**").permitAll()
                        .requestMatchers("/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**").permitAll()

                        // Login, registro y renovación de token
                        .requestMatchers("/api/v1/auth/**").permitAll()

                        // Tienda: cualquiera puede ver el catálogo
                        .requestMatchers(HttpMethod.GET, "/api/v1/productos/**", "/api/v1/categorias/**",
                                "/api/v1/locales/**", "/api/v1/redes/**").permitAll()

                        // Vendedor y Administrador: ver la lista de órdenes y su detalle
                        .requestMatchers(HttpMethod.GET, "/api/v1/boletas/**", "/api/v1/detalles-boleta/**")
                                .hasAnyAuthority(ADMIN, VENDEDOR)

                        // Cliente y Administrador: comprar (crear boleta y detalles)
                        .requestMatchers(HttpMethod.POST, "/api/v1/boletas", "/api/v1/detalles-boleta")
                                .hasAnyAuthority(CLIENTE, ADMIN)

                        // Todo lo demás de la API (CRUD, usuarios, roles...): solo Administrador
                        .requestMatchers("/api/**").hasAuthority(ADMIN)

                        // Frontend React (index.html, /assets, imágenes...): público
                        .anyRequest().permitAll())
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }
}
