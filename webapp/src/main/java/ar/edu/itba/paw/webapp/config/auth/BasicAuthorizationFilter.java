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
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import ar.edu.itba.paw.webapp.Globals;

@Component
public class BasicAuthorizationFilter extends OncePerRequestFilter {
    @Autowired
    private AuthenticationManager am;

    @Autowired
    private AuthenticationEntryPoint aep;

    @Autowired
    private UserDetailsService uds;

    @Autowired
    private JwtTokenUtil jwt;

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response,
            @NonNull FilterChain chain)
            throws ServletException, IOException {
        // If already logged with something else on the chain, don't overwrite
        if (SecurityContextHolder.getContext().getAuthentication() != null) {
            chain.doFilter(request, response);
            return;
        }

        final var header = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (header == null || !header.startsWith("Basic ")) {
            chain.doFilter(request, response);
            return;
        }

        final Credentials input;
        final WebUserDetails user;
        try {
            input = BasicAuthorizationFilter.extractAuth(header);

            // If the user isn't found, an UsernameNotFoundException
            // (extends AuthenticationException) is thrown, which results in a 401,
            // so this isn't vulnerable to enumeration attacks (fortunatelly)
            user = (WebUserDetails) uds.loadUserByUsername(input.email());
        } catch (final AuthenticationException e) {
            fail(request, response, e);
            return;
        }

        // The try catch is splitted in two because, in our case,
        // we want the user to be able to login even if locked.
        // This is achieved by setting the token's headers
        // _if and only if_ the exception raised is LockedException,
        // but still triggering the AEP commence

        try {
            // This method validates the password and
            // checks that all the user statuses are valid (true),
            // as configured in the WebUserDetails
            logger.debug("Authenticating user...");
            final var unauth = new UsernamePasswordAuthenticationToken(user, input.pass());

            final var auth = am.authenticate(unauth);
            logger.debug(auth);

            // Set the global auth variable with the authenticated data
            SecurityContextHolder.getContext().setAuthentication(auth);

            // Set the login headers
            login(request, response, user);
        } catch (final LockedException e) {
            login(request, response, user);
            fail(request, response, e);
            // Fun fact! You can't rethrow and exception to be handled by
            // following catchs. Discovered with the help of @catamuller :]
            return;
        } catch (final AuthenticationException e) {
            fail(request, response, e);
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

        final String[] values = token.split(":", 2);

        if (values.length != 2) {
            throw new BadCredentialsException("Invalid basic authentication token");
        }

        return new Credentials(values[0], values[1]);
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
                .pathSegment( "api", "users", "{username}")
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

    private record Credentials(String email, String pass) {
    }
}
