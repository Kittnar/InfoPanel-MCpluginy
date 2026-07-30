package cz.qplay.api.security;

import cz.qplay.api.config.JwtProperties;
import cz.qplay.api.repository.PanelSessionJpaRepository;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

/**
 * Čte JWT z httpOnly cookie ({@code qplay_token}), ověří podpis/expiraci a
 * navíc si u každého requestu ověří v databázi, že session (claim {@code sid})
 * ještě není odvolaná - viz obrazovka "Sessiony", kde admin může sezení
 * kdykoliv okamžitě zneplatnit i uprostřed jeho platnosti. Pokud vše sedí,
 * nastaví autentizovaného uživatele (principal = UUID hráče, authorities =
 * role z claimu {@code roles}) do Spring Security kontextu.
 */
@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final JwtProperties properties;
    private final PanelSessionJpaRepository sessions;

    public JwtAuthFilter(JwtService jwtService, JwtProperties properties, PanelSessionJpaRepository sessions) {
        this.jwtService = jwtService;
        this.properties = properties;
        this.sessions = sessions;
    }

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
                                     @NonNull HttpServletResponse response,
                                     @NonNull FilterChain filterChain) throws ServletException, IOException {
        extractToken(request).ifPresent(token -> {
            try {
                Claims claims = jwtService.parseClaims(token);
                String uuid = claims.getSubject();
                String sessionId = claims.get("sid", String.class);

                boolean sessionValid = sessionId != null
                        && sessions.findBySessionId(sessionId).map(cz.qplay.api.domain.PanelSession::isValid).orElse(false);

                if (sessionValid) {
                    var authorities = extractAuthorities(claims);
                    var auth = new UsernamePasswordAuthenticationToken(uuid, null, authorities);
                    auth.setDetails(sessionId);
                    SecurityContextHolder.getContext().setAuthentication(auth);
                } else {
                    SecurityContextHolder.clearContext();
                }
            } catch (JwtException | IllegalArgumentException ignored) {
                // neplatný/expirovaný token -> request pokračuje jako neautentizovaná
                SecurityContextHolder.clearContext();
            }
        });
        filterChain.doFilter(request, response);
    }

    @SuppressWarnings("unchecked")
    private List<SimpleGrantedAuthority> extractAuthorities(Claims claims) {
        List<String> roles = claims.get("roles", List.class);
        if (roles == null) {
            return List.of(new SimpleGrantedAuthority("PLAYER"));
        }
        return roles.stream().map(SimpleGrantedAuthority::new).toList();
    }

    private Optional<String> extractToken(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            return Optional.of(header.substring(7));
        }
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if (properties.cookieName().equals(cookie.getName())) {
                    return Optional.of(cookie.getValue());
                }
            }
        }
        return Optional.empty();
    }
}
