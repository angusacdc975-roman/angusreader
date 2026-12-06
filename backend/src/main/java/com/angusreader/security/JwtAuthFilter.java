package com.angusreader.security;

import com.angusreader.model.User;
import com.angusreader.repository.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

/**
 * Аналог middleware/auth.js: читає "Authorization: Bearer ...", завантажує користувача з БД
 * і кладе його у SecurityContext. Якщо токена немає — запит іде далі як анонімний;
 * відмову (401) формує {@link JsonAuthenticationEntryPoint}, якщо маршрут захищений.
 */
public class JwtAuthFilter extends OncePerRequestFilter {

    public static final String AUTH_ERROR_ATTR = "auth.error";

    private final JwtService jwtService;
    private final UserRepository userRepository;

    public JwtAuthFilter(JwtService jwtService, UserRepository userRepository) {
        this.jwtService = jwtService;
        this.userRepository = userRepository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        String header = request.getHeader("Authorization");

        if (header != null && header.startsWith("Bearer ") && header.length() > 7) {
            String token = header.substring(7).trim();
            Optional<String> userId = jwtService.extractUserId(token);

            if (userId.isEmpty()) {
                request.setAttribute(AUTH_ERROR_ATTR, "Invalid token");
            } else {
                Optional<User> user = userRepository.findById(userId.get());
                if (user.isEmpty()) {
                    request.setAttribute(AUTH_ERROR_ATTR, "User not found");
                } else {
                    User u = user.get();
                    var authority = new SimpleGrantedAuthority("ROLE_" + u.getRole().toUpperCase());
                    var auth = new UsernamePasswordAuthenticationToken(u, null, List.of(authority));
                    SecurityContextHolder.getContext().setAuthentication(auth);
                }
            }
        }
        chain.doFilter(request, response);
    }
}
