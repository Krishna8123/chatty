package com.example.ChatApp.Config;

import com.example.ChatApp.Service.CustomUserDetailsService;
import com.example.ChatApp.Service.JwtTokenProvider;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final Logger logger = LoggerFactory.getLogger(JwtAuthenticationFilter.class);

    private final JwtTokenProvider tokenProvider;
    private final CustomUserDetailsService customUserDetailsService;

    public JwtAuthenticationFilter(JwtTokenProvider tokenProvider,
                                   CustomUserDetailsService customUserDetailsService) {
        this.tokenProvider = tokenProvider;
        this.customUserDetailsService = customUserDetailsService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        String path = request.getRequestURI();

        // === 🛑 0) Skip WebSocket & SockJS handshake requests ===
        if (path != null && (path.startsWith("/ws") || path.contains("/sockjs"))) {
            logger.debug("Skipping JWT filter for WebSocket/SockJS request: {}", path);
            filterChain.doFilter(request, response);
            return;
        }

        // === 🧩 1) Extract JWT from Authorization header ===
        String authHeader = request.getHeader("Authorization");
        String jwt = getJwtFromRequest(request);

        logger.info("🔐 [{} {}] Incoming Authorization Header: {}", request.getMethod(), path, authHeader);
        logger.info("🔑 Extracted JWT: {}", jwt);

        // === 🛡️ 2) Validate JWT and set authentication context ===
        try {
            if (StringUtils.hasText(jwt) && tokenProvider.validateToken(jwt)) {
                String username = tokenProvider.getUsernameFromJWT(jwt);
                UserDetails userDetails = customUserDetailsService.loadUserByUsername(username);

                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
                authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                SecurityContextHolder.getContext().setAuthentication(authentication);

                logger.info("✅ JWT validated successfully for user: {}", username);
            } else {
                if (!StringUtils.hasText(jwt)) {
                    logger.debug("🚫 No JWT token found in request [{} {}]", request.getMethod(), path);
                } else {
                    logger.warn("⚠️ Invalid or expired JWT token for [{} {}]", request.getMethod(), path);
                }
            }
        } catch (Exception ex) {
            logger.error("❌ JWT validation error for [{} {}]: {}", request.getMethod(), path, ex.getMessage());
        }

        // === 3️⃣ Continue filter chain ===
        filterChain.doFilter(request, response);
    }

    // === 🔍 Helper to extract token ===
    private String getJwtFromRequest(HttpServletRequest request) {
        String bearer = request.getHeader("Authorization");
        if (StringUtils.hasText(bearer) && bearer.startsWith("Bearer ")) {
            return bearer.substring(7);
        }
        return null;
    }
}
