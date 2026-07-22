package ar.edu.itba.paw.webapp.config;

import java.io.IOException;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpMethod;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.stereotype.Component;

import ar.edu.itba.paw.models.Roles;
import ar.edu.itba.paw.webapp.config.auth.BasicAuthorizationFilter;
import ar.edu.itba.paw.webapp.config.auth.BearerAuthorizationFilter;
import ar.edu.itba.paw.webapp.config.auth.JwtTokenUtil;
import ar.edu.itba.paw.webapp.config.auth.PrivateTokenAuthorizationFilter;
import ar.edu.itba.paw.webapp.config.auth.WebUserAuthDecision;

@EnableWebSecurity
@ComponentScan({ "ar.edu.itba.paw.webapp.config.auth" })
@PropertySource({ "classpath:application.properties" })
@EnableGlobalMethodSecurity(prePostEnabled = true)
@Configuration
@SuppressWarnings("deprecation")
public class WebAuthConfig extends WebSecurityConfigurerAdapter {
    @Autowired
    private Environment env;

    @Autowired
    private UserDetailsService uds;

    @Autowired
    private WebUserAuthDecision ad;

    @Autowired
    private BearerAuthorizationFilter bearer;

    @Autowired
    private PrivateTokenAuthorizationFilter token;

    @Autowired
    private BasicAuthorizationFilter basic;

    @Override
    protected void configure(final AuthenticationManagerBuilder auth) throws Exception {
        auth.userDetailsService(this.uds).passwordEncoder(this.passwordEncoder());
    }

    @Bean
    @Override
    public AuthenticationManager authenticationManagerBean() throws Exception {
        return super.authenticationManagerBean();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public JwtTokenUtil jwtTokenUtil() throws IOException {
        final var key = this.env.getProperty("security.hs512.key");
        if (key == null) {
            throw new IOException("Missing JWT secret key");
        }

        return new JwtTokenUtil(key);
    }

    @Override
    protected void configure(final HttpSecurity http) throws Exception {
        http
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(requests -> requests
                        .requestMatchers(HttpMethod.PATCH, "/api/users/{id}")
                        .access(ad::account)

                        .requestMatchers(HttpMethod.POST, "/api/images/")
                        .authenticated()

                        .requestMatchers(HttpMethod.POST, "/api/threads/")
                        .authenticated()
                        .requestMatchers(HttpMethod.PATCH, "/api/threads/{id}")
                        .access(ad::thread)
                        .requestMatchers(HttpMethod.DELETE, "/api/threads/{id}")
                        .access(ad::thread)

                        .requestMatchers(HttpMethod.POST, "/api/answers/")
                        .authenticated()
                        .requestMatchers(HttpMethod.DELETE, "/api/answers/{id}")
                        .access(ad::answer)

                        .requestMatchers("/api/answers/{id}/upvote")
                        .authenticated()

                        .requestMatchers(HttpMethod.POST, "/api/articles/")
                        .authenticated()
                        .requestMatchers(HttpMethod.DELETE, "/api/articles/{id}")
                        .access(ad::article)

                        .requestMatchers(HttpMethod.POST, "/api/communities/")
                        .hasAuthority(Roles.Type.ADMIN.toString())

                        .requestMatchers("/api/communities/{id}/subscriptions")
                        .authenticated()

                        .requestMatchers(HttpMethod.POST,
                                "/api/reports/threads",
                                "/api/reports/answers",
                                "/api/reports/articles")
                        .authenticated()
                        .requestMatchers(HttpMethod.GET, "/api/reports/**")
                        .hasAuthority(Roles.Type.ADMIN.toString())
                        .requestMatchers(HttpMethod.PATCH, "/api/reports/**")
                        .hasAuthority(Roles.Type.ADMIN.toString()))
                .exceptionHandling(handling -> handling
                        .authenticationEntryPoint(new UnauthorizedRequestHandler())
                        .accessDeniedHandler(new ForbiddenRequestHandler()))
                .csrf(csrf -> csrf.disable())
                .cors(cors -> cors.disable())
                .headers(h -> h.cacheControl().disable())
                .addFilterBefore(basic, UsernamePasswordAuthenticationFilter.class)
                .addFilterBefore(bearer, UsernamePasswordAuthenticationFilter.class)
                .addFilterBefore(token, UsernamePasswordAuthenticationFilter.class);
    }

    @Component
    private class UnauthorizedRequestHandler implements AuthenticationEntryPoint {
        @Override
        public void commence(final HttpServletRequest request, final HttpServletResponse response,
                final AuthenticationException e)
                throws IOException {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.flushBuffer();
        }
    }

    private class ForbiddenRequestHandler implements AccessDeniedHandler {
        @Override
        public void handle(final HttpServletRequest request, final HttpServletResponse response,
                final AccessDeniedException e)
                throws IOException {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.flushBuffer();
        }
    }
}
