package ar.edu.itba.paw.webapp.config.auth;

import java.io.IOException;
import java.util.Base64;
import java.util.Date;
import java.util.concurrent.TimeUnit;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;

import ar.edu.itba.paw.models.Roles;
import ar.edu.itba.paw.models.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.MacAlgorithm;
import lombok.extern.slf4j.Slf4j;

/**
 * "Inspired" by:
 *
 * @see https://github.com/jwtk/jjwt?tab=readme-ov-file#jwt-signed-with-hmac
 * @see https://github.com/JuArce/PAW_PopCult/blob/master/webapp/src/main/java/ar/edu/itba/paw/webapp/auth/JwtTokenUtil.java
 */
@Slf4j
@Component
public class JwtTokenUtil {
    @Autowired
    private UserDetailsService userDetailsService;

    private final SecretKey key;

    private static final MacAlgorithm alg = Jwts.SIG.HS512;

    private static final long SESSION_EXPIRY_TIME = TimeUnit.MINUTES.toMillis(5);
    private static final long REFRESH_EXPIRY_TIME = TimeUnit.DAYS.toMillis(28);

    public JwtTokenUtil(final String token) throws IOException {
        this.key = Keys.hmacShaKeyFor(Base64.getDecoder().decode(token));
    }

    public Parse parse(final String jws) {
        Claims content;
        boolean expired = false;
        try {
            content = Jwts
                    .parser()
                    .verifyWith(key)
                    .build()
                    .parseSignedClaims(jws)
                    .getPayload();

            log.debug("Got user: {}", content.getSubject());
        } catch (ExpiredJwtException e) {
            log.debug("Wow, that's an old token!");
            expired = true;

            content = e.getClaims();
            log.debug("Got user: {}", content.getSubject());
        } catch (JwtException | IllegalArgumentException e) {
            log.debug("Invalid token", e);
            return null;
        }

        try {
            return new Parse(userDetailsService.loadUserByUsername(content.getSubject()), expired);
        } catch (UsernameNotFoundException e) {
            return null;
        }
    }

    public Create create(final User user) {
        log.debug("Creating token for user: {}", user.getUsername());
        final String session = Jwts.builder()
                .subject(user.getUsername())
                .claim("roles", user.getRoles().stream().map(Roles::toString).toArray(String[]::new))
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + SESSION_EXPIRY_TIME))
                .signWith(key, alg).compact();

        final String refresh = Jwts.builder()
                .subject(user.getUsername())
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + REFRESH_EXPIRY_TIME))
                .signWith(key, alg).compact();

        log.debug("Created token: {} {}", session, refresh);
        return new Create(session, refresh);
    }

    public record Parse(UserDetails user, boolean expired) {
    };

    public record Create(String session, String refresh) {
    };
}
