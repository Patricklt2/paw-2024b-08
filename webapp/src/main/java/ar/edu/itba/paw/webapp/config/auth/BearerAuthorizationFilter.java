package ar.edu.itba.paw.webapp.config.auth;

import java.io.IOException;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.HttpHeaders;
import javax.ws.rs.core.UriInfo;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.CredentialsExpiredException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import ar.edu.itba.paw.webapp.Globals;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class BearerAuthorizationFilter extends OncePerRequestFilter {
    @Autowired
    private AuthenticationManager am;

    @Autowired
    private AuthenticationEntryPoint aep;

    @Autowired
    private JwtTokenUtil jwt;

    @Context
    private UriInfo uri;

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain chain) throws ServletException, IOException {
        // If already logged with something else on the chain, don't overwrite
        if (SecurityContextHolder.getContext().getAuthentication() != null) {
            chain.doFilter(request, response);
            return;
        }

        try {
            final var sessionHeader = request.getHeader(HttpHeaders.AUTHORIZATION);
            final var refreshHeader = request.getHeader(Globals.REFRESH_TOKEN_HEADER);

            log.debug("Got header: {}", sessionHeader);

            if (sessionHeader == null || !sessionHeader.startsWith("Bearer ")) {
                log.debug("No bearer token found");
                chain.doFilter(request, response);
                return;
            }

            final var sessionToken = sessionHeader.split(" ")[1].trim();
            log.debug("Got token: {}", sessionToken);

            if (sessionToken.isEmpty()) {
                log.debug("Empty token");
                chain.doFilter(request, response);
                return;
            }

            final var sessionParsed = jwt.parse(sessionToken);
            log.debug("Got user details: {}", sessionParsed);

            if (sessionParsed == null || sessionParsed.refresh()) {
                log.debug("Invalid user details");
                // Technically the wrong exception, as it wasn't yet
                // verified that the account isn't locked nor disabled
                throw new BadCredentialsException("Invalid session token");
            }

            if (sessionParsed.expired() && refreshHeader == null) {
                log.debug("Session expired with no refresh token");
                throw new CredentialsExpiredException("Expired session token");
            }

            // Even if the session token isn't exipired, allow getting a new one
            if (refreshHeader != null) {
                log.debug("Got refresh header: {}", refreshHeader);

                if (!refreshHeader.startsWith("Bearer ")) {
                    log.debug("No bearer token found");
                    throw new CredentialsExpiredException("Expired session token");
                }

                final var refreshToken = refreshHeader.split(" ")[1].trim();
                log.debug("Got refresh token: {}", refreshToken);

                if (refreshToken.isEmpty()) {
                    log.debug("Empty refresh token");
                    throw new CredentialsExpiredException("Expired session token");
                }

                final var refreshParsed = jwt.parse(refreshToken);
                if (refreshParsed == null || !refreshParsed.refresh() || refreshParsed.expired()) {
                    log.debug("Invalid or expired refresh token");
                    // Technically the wrong exception, as it wasn't yet
                    // verified that the account isn't locked nor disabled
                    throw new BadCredentialsException("Invalid refresh token");
                }

                if (!refreshParsed.match(sessionParsed)) {
                    log.debug("Refresh token user does not match session user");
                    // Technically the wrong exception, as it wasn't yet
                    // verified that the account isn't locked nor disabled
                    throw new BadCredentialsException("Invalid tokens");
                }

                log.debug("Accepted refresh token");
                // The login can be reached by anyone, even if locked or not enabled.
                // This last one is not a big deal, since for reaching this state,
                // the user must have logged in via Basic to get the tokens, so the
                // account status validation is always asserted there.
                login(refreshParsed.user(), response);
            }

            log.debug("Setting authentication");
            final var authentication = new UsernamePasswordAuthenticationToken(
                    sessionParsed.user(),
                    sessionParsed.user().getPassword(),
                    sessionParsed.user().getAuthorities());

            // Even if we already know the tokens are valid, calling authenticate
            // ensures the user status is verified (enabled and not locked, as
            // defined in our WebUserDetails)
            am.authenticate(authentication);

            // Set the global auth variable with the authenticated data
            SecurityContextHolder.getContext().setAuthentication(authentication);
        } catch (final AuthenticationException e) {
            fail(request, response, e);
            return;
        }

        chain.doFilter(request, response);
    }

    /**
     * Sets the required headers to commit a login
     *
     * @param user     The user details
     * @param response The HTTP response object
     */
    private void login(final WebUserDetails user, final HttpServletResponse response) {
        final var token = jwt.create(user.getUser());
        final var link = uri.getBaseUriBuilder().path("users").path(user.getUser().getUsername()).build().toString();

        response.setHeader(Globals.USERLINK_TOKEN_HEADER, link);
        response.setHeader(Globals.SESSION_TOKEN_HEADER, token.session());
        response.setHeader(HttpHeaders.CACHE_CONTROL, "no-store");
    }

    /**
     * Handle a failed authentication
     *
     * @param request  The HTTP request object
     * @param response The HTTP response object
     * @param e        The authentication exception that failed
     */
    private void fail(final HttpServletRequest request, final HttpServletResponse response,
            final AuthenticationException e) throws IOException, ServletException {
        SecurityContextHolder.clearContext();
        aep.commence(request, response, e);
    }
}
