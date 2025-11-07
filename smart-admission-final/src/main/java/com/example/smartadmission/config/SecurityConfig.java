package com.example.smartadmission.config;

// УБРАЛИ LOMBOK
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfigurationSource;
import jakarta.servlet.http.HttpServletResponse;

@Configuration
public class SecurityConfig {

    private final AuthenticationProvider authenticationProvider;
    private final JwtAuthenticationFilter jwtAuthFilter;
    private final CorsConfigurationSource corsConfigurationSource;

    // ДОБАВИЛИ КОНСТРУКТОР ВРУЧНУЮ
    public SecurityConfig(AuthenticationProvider authenticationProvider,
                          JwtAuthenticationFilter jwtAuthFilter,
                          CorsConfigurationSource corsConfigurationSource) {
        this.authenticationProvider = authenticationProvider;
        this.jwtAuthFilter = jwtAuthFilter;
        this.corsConfigurationSource = corsConfigurationSource;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // 1. Используем настройку CORS
                .cors(cors -> cors.configurationSource(corsConfigurationSource))

                // 2. VVV ВОТ ИСПРАВЛЕНИЕ 403 VVV
                // Отключаем CSRF (исправляет 403 Forbidden на /enrollees)
                .csrf(AbstractHttpConfigurer::disable)
                // ^^^                       ^^^

                // 3. Настраиваем права доступа
                .authorizeHttpRequests(auth -> auth
                        // 3a. Исправляет 401/403 Preflight (CORS) - ВАЖНО: должен быть первым!
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                        // 3b. Публичные маршруты
                        .requestMatchers(HttpMethod.POST, "/api/auth/**", "/api/send-message").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/enrollees/ranking").permitAll()

                        // 3c. Защищенные маршруты - разрешаем POST для создания заявки
                        .requestMatchers(HttpMethod.POST, "/api/enrollees").authenticated()
                        .requestMatchers(HttpMethod.GET, "/api/enrollees/**").authenticated()

                        // 3d. Закрыть все остальное
                        .anyRequest().authenticated()
                )
                // 4. Настраиваем сессию на STATELESS
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                // 5. Указываем AuthenticationProvider
                .authenticationProvider(authenticationProvider)

                // 6. Добавляем JWT-фильтр
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class)
                
                // 7. Обработка ошибок аутентификации
                .exceptionHandling(exceptions -> exceptions
                        .authenticationEntryPoint((request, response, authException) -> {
                            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                            response.setContentType("application/json;charset=UTF-8");
                            response.getWriter().write("{\"error\":\"Unauthorized\",\"message\":\"Требуется аутентификация. Пожалуйста, войдите в систему.\"}");
                        })
                        .accessDeniedHandler((request, response, accessDeniedException) -> {
                            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                            response.setContentType("application/json;charset=UTF-8");
                            response.getWriter().write("{\"error\":\"Forbidden\",\"message\":\"Доступ запрещен. Проверьте токен авторизации.\"}");
                        })
                );

        return http.build();
    }
}

