package ar.edu.itba.paw.webapp.config.auth;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.ws.rs.core.HttpHeaders;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import ar.edu.itba.paw.webapp.Globals;

@Component
public class BasicAuthorizationFilter extends OncePerRequestFilter {
    @Autowired
    private AuthenticationManager am;

    @Autowired
    private AuthenticationEntryPoint aep;

    @Autowired
    private JwtTokenUtil jwt;

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response,
            @NonNull FilterChain chain)
            throws ServletException, IOException {
        final String header = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (header == null || !header.startsWith("Basic ")) {
            chain.doFilter(request, response);
            return;
        }

        try {
            final var input = BasicAuthorizationFilter.extractAuth(header);
            final var unauth = new UsernamePasswordAuthenticationToken(input.email(), input.pass());

            logger.debug("Authenticating user...");
            final var auth = am.authenticate(unauth);
            logger.debug(auth);

            SecurityContextHolder.getContext().setAuthentication(auth);
            final var token = jwt.create(((WebUserDetails) auth.getPrincipal()).getUser());

            response.setHeader(Globals.SESSION_TOKEN_HEADER, token.session());
            response.setHeader(Globals.REFRESH_TOKEN_HEADER, token.refresh());
            response.setHeader(HttpHeaders.CACHE_CONTROL, "no-store");
        } catch (final AuthenticationException failed) {
            SecurityContextHolder.clearContext();
            aep.commence(request, response, failed);
            return;
        }

        chain.doFilter(request, response);
    }

    /**
     * Extract the Basic Authorization header into user and pass.
     *
     * @param header The header to extract and decode
     * @return The credentials
     * @throws BadCredentialsException if the Basic value is not valid Base64
     * @throws BadCredentialsException if the value does not contain a credentials
     *                                 string (username:password)
     */
    private static Credentials extractAuth(String header) {
        final byte[] base64Token = header.split(" ")[1].trim().getBytes(StandardCharsets.UTF_8);

        final String token;
        try {
            token = new String(Base64.getDecoder().decode(base64Token), StandardCharsets.UTF_8);
        } catch (IllegalArgumentException e) {
            throw new BadCredentialsException("Failed to decode basic authentication token");
        }

        final String[] values = token.split(":");

        if (values.length != 2) {
            throw new BadCredentialsException("Invalid basic authentication token");
        }

        return new Credentials(values[0], values[1]);
    }

    private record Credentials(String email, String pass) {
    }
}
