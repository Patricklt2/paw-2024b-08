package ar.edu.itba.paw.webapp.config.auth;

import java.io.IOException;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.ws.rs.core.HttpHeaders;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import ar.edu.itba.paw.services.EmailValidationService;
import ar.edu.itba.paw.services.UserService;
import ar.edu.itba.paw.webapp.Globals;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class PrivateTokenAuthorizationFilter extends OncePerRequestFilter {
    @Autowired
    private AuthenticationEntryPoint aep;

    @Autowired
    private UserDetailsService uds;

    @Autowired
    private UserService us;

    @Autowired
    private EmailValidationService evs;

    @Autowired
    private JwtTokenUtil jwt;

    @Override
    protected void doFilterInternal(
            final @NonNull HttpServletRequest request,
            final @NonNull HttpServletResponse response,
            final @NonNull FilterChain chain) throws ServletException, IOException {
        // If already logged with something else on the chain, don't overwrite
        if (SecurityContextHolder.getContext().getAuthentication() != null) {
            chain.doFilter(request, response);
            return;
        }

        try {
            final var header = request.getHeader(HttpHeaders.AUTHORIZATION);
            final var username = request.getHeader(Globals.USERNAME_HEADER);

            log.debug("Got header: {}", header);

            // https://datatracker.ietf.org/doc/html/rfc9577
            // It isn't _exactly_ this use case, but close enough
            if (header == null || !header.startsWith("PrivateToken ")) {
                chain.doFilter(request, response);
                return;
            }

            final var token = header.split(" ")[1].trim();
            log.debug("Got token: {}", token);

            if (token.isEmpty()) {
                log.debug("Empty token");
                chain.doFilter(request, response);
                return;
            }

            log.debug("Got username: {}", username);

            if (username == null || username.isBlank()) {
                log.debug("Empty username");
                chain.doFilter(request, response);
                return;
            }

            final var email = username + "@itba.edu.ar";
            log.debug("Got email: {}", email);

            final var validation = evs.findByToken(token);
            if (validation == null) {
                log.debug("Token not found");
                throw new UsernameNotFoundException("Invalid token");
            }

            var details = (WebUserDetails) uds.loadUserByUsername(email);
            if (!details.getUser().equals(validation.getUser())) {
                log.debug("Input user doesn't match token user");
                throw new BadCredentialsException("Invalid user");
            }

            us.verifyUser(details.getUser());

            // Refresh the user details with the new authorities
            details = (WebUserDetails) uds.loadUserByUsername(email);

            log.debug("Setting authentication");
            final var auth = UsernamePasswordAuthenticationToken.authenticated(
                    details.getUser(),
                    null, // We don't know the password, only the hash
                    details.getAuthorities());

            if (!details.isEnabled()) {
                throw new DisabledException("User is disabled");
            }

            if (!details.isAccountNonExpired()) {
                throw new LockedException("User account is locked");
            }

            // Set the global auth variable with the authenticated data
            SecurityContextHolder.getContext().setAuthentication(auth);

            login(request, response, details);
        } catch (final AuthenticationException e) {
            fail(request, response, e);
            return;
        }

        chain.doFilter(request, response);
    }

    /**
     * Sets the required headers to commit a login
     *
     * @param request  The HTTP request object
     * @param response The HTTP response object
     * @param user     The user details
     */
    private void login(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response,
            final WebUserDetails user) {
        final var token = jwt.create(user.getUser());

        final var uri = ServletUriComponentsBuilder.fromRequest(request);
        final var link = uri.replacePath(request.getContextPath())
                .pathSegment("api", "users", "{username}")
                .build(user.getUser().getUsername()).toString();

        response.setHeader(Globals.USER_LINK_HEADER, link);
        response.setHeader(Globals.SESSION_TOKEN_HEADER, token.session());
        response.setHeader(Globals.REFRESH_TOKEN_HEADER, token.refresh());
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
