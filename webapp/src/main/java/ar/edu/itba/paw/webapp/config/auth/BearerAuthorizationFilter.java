package ar.edu.itba.paw.webapp.config.auth;

import java.io.IOException;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.ws.rs.core.HttpHeaders;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import ar.edu.itba.paw.webapp.Globals;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class BearerAuthorizationFilter extends OncePerRequestFilter {
    @Autowired
    private JwtTokenUtil jwt;

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain chain) throws ServletException, IOException {
        // TODO: remove X-Plain header
        response.addHeader("X-Plain", "Testing bearer filter");

        final var header = request.getHeader(HttpHeaders.AUTHORIZATION);
        final var refreshHeader = request.getHeader(Globals.REFRESH_TOKEN_HEADER);

        log.debug("Got header: {}", header);

        if (header == null || !header.startsWith("Bearer ")) {
            log.debug("No bearer token found");
            // TODO: remove X-Plain header
            response.addHeader("X-Plain", "No bearer token found");
            chain.doFilter(request, response);
            return;
        }

        final var token = header.split(" ")[1].trim();
        log.debug("Got token: {}", token);

        if (token.isEmpty()) {
            log.debug("Empty token");
            // TODO: remove X-Plain header
            response.addHeader("X-Plain", "Empty token");
            chain.doFilter(request, response);
            return;
        }

        final var parsed = jwt.parse(token);
        log.debug("Got user details: {}", parsed);

        if (parsed == null || parsed.refresh() || !parsed.user().isAccountNonLocked()
                || SecurityContextHolder.getContext().getAuthentication() != null) {
            log.debug("Invalid user details");
            // TODO: remove X-Plain header
            response.addHeader("X-Plain", "Invalid user details");
            if (parsed != null) {
                response.addHeader("X-Plain", "Account locked: " + !parsed.user().isAccountNonLocked());
                response.addHeader("X-Plain", "Authentication already set: " +
                        (SecurityContextHolder.getContext().getAuthentication() != null));
                response.addHeader("X-Plain", "Is refresh token: " + parsed.refresh());
            }
            chain.doFilter(request, response);
            return;
        }

        if (parsed.expired() && refreshHeader == null) {
            log.debug("Session expired with no refresh token");
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            // TODO: remove X-Plain header
            response.addHeader("X-Plain", "Session expired with no refresh token");
            return;
        }

        if (refreshHeader != null) {
            log.debug("Got refresh header: {}", refreshHeader);

            // TODO: validate BEARER prefix
            final var refreshToken = refreshHeader.split(" ")[1].trim();
            log.debug("Got refresh token: {}", refreshToken);

            if (refreshToken.isEmpty()) {
                log.debug("Empty refresh token");
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                // TODO: remove X-Plain header
                response.addHeader("X-Plain", "Empty refresh token");
                return;
            }

            final var refreshParsed = jwt.parse(refreshToken);
            if (refreshParsed == null || !refreshParsed.refresh() || refreshParsed.expired()) {
                log.debug("Invalid or expired refresh token");
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                // TODO: remove X-Plain header
                response.addHeader("X-Plain", "Invalid or expired refresh token");
                return;
            }

            if (!refreshParsed.match(parsed)) {
                log.debug("Refresh token user does not match session user");
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                // TODO: remove X-Plain header
                response.addHeader("X-Plain", "Refresh token user does not match session user");
                return;
            }

            log.debug("Accepted refresh token");

            final var new_tokens = jwt.create(parsed.user().getUser());
            response.setHeader(Globals.SESSION_TOKEN_HEADER, new_tokens.session());
        }

        log.debug("Setting authentication");
        final var authentication = new UsernamePasswordAuthenticationToken(
                parsed.user().getUsername(),
                parsed.user().getPassword(),
                parsed.user().getAuthorities());
        authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        // TODO: remove X-Plain header
        response.addHeader("X-Plain", "Authenticated");
        chain.doFilter(request, response);
    }
}
