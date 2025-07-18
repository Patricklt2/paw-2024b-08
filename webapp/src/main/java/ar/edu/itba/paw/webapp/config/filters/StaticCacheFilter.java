package ar.edu.itba.paw.webapp.config.filters;

import org.springframework.lang.NonNull;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import java.io.IOException;

public class StaticCacheFilter extends OncePerRequestFilter {
    public static final int MAX_TIME = 31536000;

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain chain)
            throws ServletException, IOException {
        response.setHeader("Cache-Control", String.format("public, max-age=%d, inmutable", MAX_TIME));
        chain.doFilter(request, response);
    }
}
