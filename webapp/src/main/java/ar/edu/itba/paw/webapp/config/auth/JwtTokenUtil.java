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
    private static final int EXPIRY_TIME = (int) TimeUnit.DAYS.toSeconds(28);

    public JwtTokenUtil(final String token) throws IOException {
        this.key = Keys.hmacShaKeyFor(Base64.getDecoder().decode(token));
    }

    public UserDetails parse(final String jws) {
        try {
            final Claims content = Jwts
                    .parser()
                    .verifyWith(key)
                    .build()
                    .parseSignedClaims(jws)
                    .getPayload();

            if (new Date(System.currentTimeMillis()).after(content.getExpiration())) {
                log.debug("Wow, that's an old token!");
                return null;
            }

            log.debug("Got user: {}", content.getSubject());
            return userDetailsService.loadUserByUsername(content.getSubject());
        } catch (JwtException | IllegalArgumentException | UsernameNotFoundException e) {
            log.debug("Invalid token", e);
            return null;
        }
    }

    public String create(final User user) {
        log.debug("Creating token for user: {}", user.getUsername());
        return Jwts.builder()
                .subject(user.getUsername())
                .claim("roles", user.getRoles().stream().map(Roles::toString).toArray(String[]::new))
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + EXPIRY_TIME))
                .signWith(key, alg).compact();
    }
}
