package com.example.smartadmission.config;

// VVV  ИМПОРТИРУЕМ ЛОГГЕР И ОШИБКИ JWT  VVV
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.security.SignatureException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
// ^^^                                    ^^^

import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;

    // VVV  ДОБАВЛЯЕМ ЛОГГЕР (для отладки)  VVV
    private static final Logger logger = LoggerFactory.getLogger(JwtAuthenticationFilter.class);

    public JwtAuthenticationFilter(JwtService jwtService, UserDetailsService userDetailsService) {
        this.jwtService = jwtService;
        this.userDetailsService = userDetailsService;
    }

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {

        final String authHeader = request.getHeader("Authorization");
        final String jwt;
        final String userEmail;

        // Логируем запрос для отладки
        logger.info("Request to: {} method: {} with Authorization header: {}", 
                    request.getRequestURI(), request.getMethod(),
                    authHeader != null ? "present" : "missing");

        // Пропускаем OPTIONS запросы (preflight) без проверки токена
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            logger.info("Skipping OPTIONS request for {}", request.getRequestURI());
            filterChain.doFilter(request, response);
            return;
        }
        
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            logger.warn("No valid Authorization header found for {} - request will be rejected if authentication required", 
                       request.getRequestURI());
            filterChain.doFilter(request, response); // (Пропускаем, если нет токена)
            return;
        }

        jwt = authHeader.substring(7); // "Bearer " = 7 символов

        // VVV  ДОБАВЛЯЕМ БЛОК TRY...CATCH ДЛЯ БЕЗОПАСНОСТИ  VVV
        try {
            userEmail = jwtService.extractUsername(jwt); // (Он же email)

            // Если токен есть, но юзер еще не "в системе"
            if (userEmail != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                UserDetails userDetails = this.userDetailsService.loadUserByUsername(userEmail);

                // Если токен валидный
                if (jwtService.isTokenValid(jwt, userDetails)) {
                    // Создаем "билет" аутентификации
                    UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                            userDetails,
                            null, // (У нас нет credentials)
                            userDetails.getAuthorities()
                    );
                    authToken.setDetails(
                            new WebAuthenticationDetailsSource().buildDetails(request)
                    );
                    // "Впускаем" пользователя в систему
                    SecurityContextHolder.getContext().setAuthentication(authToken);
                    logger.info("Authenticated user: {}", userEmail); // (Лог успеха)
                } else {
                    logger.warn("JWT token is invalid for user: {}", userEmail);
                }
            }

        } catch (ExpiredJwtException e) {
            logger.warn("JWT token is expired for request {}: {}", request.getRequestURI(), e.getMessage());
        } catch (SignatureException e) {
            logger.warn("JWT signature validation failed for request {}: {}", request.getRequestURI(), e.getMessage());
        } catch (MalformedJwtException e) {
            logger.warn("JWT token is malformed for request {}: {}", request.getRequestURI(), e.getMessage());
        } catch (Exception e) {
            logger.error("Could not set user authentication in security context for request: {}", 
                        request.getRequestURI(), e);
            // Не прерываем цепочку фильтров, пусть Spring Security обработает
        }
        // ^^^  КОНЕЦ БЛОКА TRY...CATCH  ^^^

        filterChain.doFilter(request, response); // (Всегда передаем запрос дальше)
    }
}
