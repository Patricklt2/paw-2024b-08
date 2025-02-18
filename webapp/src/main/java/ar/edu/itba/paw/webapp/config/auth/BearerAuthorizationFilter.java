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
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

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
        final String header = request.getHeader(HttpHeaders.AUTHORIZATION);
        log.debug("Got header: {}", header);

        if (header == null || !header.startsWith("Bearer ")) {
            log.debug("No bearer token found");
            chain.doFilter(request, response);
            return;
        }

        final String token = header.split(" ")[1].trim();
        log.debug("Got token: {}", token);

        if (token.isEmpty()) {
            log.debug("Empty token");
            chain.doFilter(request, response);
            return;
        }

        UserDetails userDetails = jwt.parse(token);
        log.debug("Got user details: {}", userDetails);

        if (userDetails == null || !userDetails.isAccountNonLocked()
                || SecurityContextHolder.getContext().getAuthentication() != null) {
            log.debug("Invalid user details");
            chain.doFilter(request, response);
            return;
        }

        log.debug("Setting authentication");
        final UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                userDetails.getUsername(),
                userDetails.getPassword(),
                userDetails.getAuthorities());
        authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        response.setHeader(HttpHeaders.AUTHORIZATION, header);
        chain.doFilter(request, response);
    }
}
