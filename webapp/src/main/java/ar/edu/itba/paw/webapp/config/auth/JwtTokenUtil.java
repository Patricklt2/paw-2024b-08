package ar.edu.itba.paw.webapp.config.auth;

import java.io.IOException;
import java.util.Base64;
import java.util.Date;
import java.util.concurrent.TimeUnit;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;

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
    private UserDetailsService uds;

    private final SecretKey key;

    private static final MacAlgorithm alg = Jwts.SIG.HS512;

    private static final long SESSION_EXPIRY_TIME = TimeUnit.MINUTES.toMillis(5);
    private static final long REFRESH_EXPIRY_TIME = TimeUnit.DAYS.toMillis(28);

    public JwtTokenUtil(final String token) throws IOException {
        this.key = Keys.hmacShaKeyFor(Base64.getDecoder().decode(token));
    }

    public Parse parse(final String jws) {
        Claims content;
        var expired = false;
        try {
            content = Jwts
                    .parser()
                    .verifyWith(key)
                    .build()
                    .parseSignedClaims(jws)
                    .getPayload();
        } catch (ExpiredJwtException e) {
            log.debug("Wow, that's an old token!");

            expired = true;
            content = e.getClaims();
        } catch (JwtException | IllegalArgumentException e) {
            log.debug("Invalid token", e);
            return null;
        }

        log.debug("Got user: {}", content.getSubject());
        final var refresh = content.get("refresh", Boolean.class);

        try {
            final var user = (WebUserDetails) uds.loadUserByUsername(content.getSubject());
            return new Parse(user.getUser().getId(), user, refresh, expired);
        } catch (UsernameNotFoundException e) {
            return null;
        }
    }

    public Create create(final User user) {
        final var email = user.getEmail();
        log.debug("Creating token for email: {}", email);

        final var roles = user.getRoles().stream().map(Object::toString).toArray(String[]::new);
        log.debug("With roles: {}", (Object) roles);

        final var session = Jwts.builder()
                .subject(email)
                .claim("roles", roles)
                .claim("refresh", false)
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + SESSION_EXPIRY_TIME))
                .signWith(key, alg).compact();

        final var refresh = Jwts.builder()
                .subject(email)
                .claim("refresh", true)
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + REFRESH_EXPIRY_TIME))
                .signWith(key, alg).compact();

        log.debug("Created tokens: {} and {}", session, refresh);
        return new Create(session, refresh);
    }

    public record Parse(long id, WebUserDetails user, boolean expired, boolean refresh) {
        public boolean match(Parse that) {
            return this.id == that.id;
        }
    };

    public record Create(String session, String refresh) {
    };
}
