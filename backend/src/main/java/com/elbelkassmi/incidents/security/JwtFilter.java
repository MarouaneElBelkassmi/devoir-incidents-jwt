package com.elbelkassmi.incidents.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class JwtFilter extends OncePerRequestFilter {

    /** Raison du refus, relue par RestSecurityErrors pour composer la reponse 401. */
    static final String ERROR_ATTRIBUTE = "jwt.error";

    private final JwtService jwtService;
    private final AppUserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            try {
                authenticate(header.substring(7), request);
            } catch (ExpiredJwtException e) {
                request.setAttribute(ERROR_ATTRIBUTE, "Token expiré");
            } catch (JwtException | IllegalArgumentException | UsernameNotFoundException e) {
                request.setAttribute(ERROR_ATTRIBUTE, "Token invalide");
            }
        }
        chain.doFilter(request, response);
    }

    private void authenticate(String token, HttpServletRequest request) {
        Claims claims = jwtService.parse(token);
        // Le role et l'etat du compte viennent de la base : une desactivation est immediate.
        AppUserDetails details = userDetailsService.loadUserByUsername(claims.getSubject());
        if (!details.user().getId().equals(claims.get("uid", Long.class))) {
            request.setAttribute(ERROR_ATTRIBUTE, "Token invalide");
            return;
        }
        if (!details.isEnabled()) {
            request.setAttribute(ERROR_ATTRIBUTE, "Compte désactivé");
            return;
        }
        var authentication = new UsernamePasswordAuthenticationToken(details, null, details.getAuthorities());
        authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
    }
}
