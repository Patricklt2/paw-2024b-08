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

import ar.edu.itba.paw.models.Roles;
import ar.edu.itba.paw.webapp.config.auth.BasicAuthorizationFilter;
import ar.edu.itba.paw.webapp.config.auth.BearerAuthorizationFilter;
import ar.edu.itba.paw.webapp.config.auth.JwtTokenUtil;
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
    private UserDetailsService userDetailsService;

    @Autowired
    private WebUserAuthDecision ad;

    @Autowired
    private BearerAuthorizationFilter bearer;

    @Autowired
    private BasicAuthorizationFilter basic;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Override
    protected void configure(AuthenticationManagerBuilder auth) throws Exception {
        auth.userDetailsService(userDetailsService).passwordEncoder(passwordEncoder());
    }

    @Bean
    @Override
    public AuthenticationManager authenticationManagerBean() throws Exception {
        return super.authenticationManagerBean();
    }

    @Bean
    public AuthenticationEntryPoint authenticationEntryPoint() {
        return new UnauthorizedRequestHandler();
    }

    @Bean
    public JwtTokenUtil jwtTokenUtil() throws IOException {
        final String token = env.getProperty("security.hs512.key");

        if (token == null) {
            throw new IOException("Missing JWT secret key");
        }

        return new JwtTokenUtil(token);
    }

    @Override
    protected void configure(HttpSecurity http) throws Exception {
        http
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(requests -> requests
                        .requestMatchers(HttpMethod.PATCH, "/api/users")
                        .authenticated()

                        .requestMatchers(HttpMethod.POST, "/api/sessions")
                        .authenticated()

                        .requestMatchers(HttpMethod.POST, "/api/images")
                        .authenticated()

                        .requestMatchers(HttpMethod.POST, "/api/threads")
                        .authenticated()
                        .requestMatchers(HttpMethod.PATCH, "/api/threads/{id}")
                        .access(ad::ownsThread)
                        .requestMatchers(HttpMethod.DELETE, "/api/threads/{id}")
                        .access(ad::ownsThread)

                        .requestMatchers(HttpMethod.POST, "/api/answers")
                        .authenticated()
                        .requestMatchers(HttpMethod.DELETE, "/api/answers/{id}")
                        .access(ad::ownsAnswer)
                        .requestMatchers(HttpMethod.POST, "/api/answers/{id}/answers")
                        .access(ad::ownsAnswer)

                        .requestMatchers("/api/answers/{id}/upvote")
                        .authenticated()

                        .requestMatchers(HttpMethod.POST, "/api/articles")
                        .authenticated()
                        .requestMatchers(HttpMethod.DELETE, "/api/articles/{id}")
                        .access(ad::ownsArticle)

                        .requestMatchers(HttpMethod.POST, "/api/communities")
                        .hasAuthority(Roles.Type.ADMIN.toString())

                        .requestMatchers("/api/communities/{name}/subscriptions")
                        .authenticated()

                        .requestMatchers(HttpMethod.GET, "/api/search/users")
                        .hasAuthority(Roles.Type.ADMIN.toString())

                        .requestMatchers(HttpMethod.POST,
                                "/api/reports/threads",
                                "/api/reports/answers",
                                "/api/reports/articles")
                        .authenticated()
                        .requestMatchers(HttpMethod.GET, "/api/reports/**")
                        .hasAuthority(Roles.Type.ADMIN.toString())
                        .requestMatchers(HttpMethod.PATCH, "/api/reports/**")
                        .hasAuthority(Roles.Type.ADMIN.toString())

                        .requestMatchers("/api/admins/**")
                        .hasAuthority(Roles.Type.ADMIN.toString())

                        .requestMatchers(HttpMethod.DELETE,
                                "/api/threads/{id}",
                                "/api/answers/{id}",
                                "/api/articles/{id}",
                                "/api/communities/{id}")
                        .hasAuthority(Roles.Type.ADMIN.toString()))
                .exceptionHandling(handling -> handling
                        .authenticationEntryPoint(new UnauthorizedRequestHandler())
                        .accessDeniedHandler(new ForbiddenRequestHandler()))
                .csrf(csrf -> csrf.disable())
                .cors(cors -> cors.disable())
                .headers(h -> h.cacheControl().disable())
                .addFilterBefore(basic, UsernamePasswordAuthenticationFilter.class)
                .addFilterBefore(bearer, UsernamePasswordAuthenticationFilter.class);
    }

    private class UnauthorizedRequestHandler implements AuthenticationEntryPoint {
        @Override
        public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException e)
                throws IOException {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
        }
    }

    private class ForbiddenRequestHandler implements AccessDeniedHandler {
        @Override
        public void handle(HttpServletRequest request, HttpServletResponse response, AccessDeniedException e)
                throws IOException {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
        }
    }
}
