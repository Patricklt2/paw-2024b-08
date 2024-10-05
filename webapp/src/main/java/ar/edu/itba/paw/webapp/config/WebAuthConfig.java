package ar.edu.itba.paw.webapp.config;

import java.util.Objects;
import java.util.concurrent.TimeUnit;

import ar.edu.itba.paw.models.UserAnswer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.builders.WebSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import ar.edu.itba.paw.models.Roles;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.models.UserThread;
import ar.edu.itba.paw.models.exceptions.NotFoundException;
import ar.edu.itba.paw.services.UserAnswerService;
import ar.edu.itba.paw.services.UserThreadService;
import ar.edu.itba.paw.webapp.config.auth.WebUserDetails;

@EnableWebSecurity
@ComponentScan({ "ar.edu.itba.paw.webapp.config.auth" })
@PropertySource({ "classpath:application.properties" })
@Configuration
@SuppressWarnings("deprecation")
public class WebAuthConfig extends WebSecurityConfigurerAdapter {
    @Autowired
    private Environment env;

    @Autowired
    private UserDetailsService userDetailsService;

    @Autowired
    private UserThreadService ts;

    @Autowired
    private UserAnswerService as;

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

    @Override
    public void configure(WebSecurity web) throws Exception {
        web.ignoring().requestMatchers("/css/**", "/js/**", "/resources/**", "/403");
    }

    // TODO: Move to a separate class
    private AuthorizationDecision ownsProfile(Authentication auth, String username) {
        if (auth == null || !(auth.getPrincipal() instanceof WebUserDetails details)) {
            return new AuthorizationDecision(false);
        }

        User user = details.getUser();

        return new AuthorizationDecision(
                Objects.equals(username, user.getUsername()) && user.getRoles().contains(Roles.USER));
    };

    // TODO: Move to a separate class
    private AuthorizationDecision ownsThread(Authentication auth, long threadId) {
        if (auth == null || !(auth.getPrincipal() instanceof WebUserDetails details)) {
            return new AuthorizationDecision(false);
        }

        User user = details.getUser();
        UserThread thread = ts.findById(threadId).orElseThrow(() -> new NotFoundException("Thread", null));

        return new AuthorizationDecision(
                Objects.equals(thread.getUser(), user) && user.getRoles().contains(Roles.USER));
    };

    // TODO: Move to a separate class
    private AuthorizationDecision canReplyThread(Authentication auth, long threadId) {
        if (auth == null || !(auth.getPrincipal() instanceof WebUserDetails details)) {
            return new AuthorizationDecision(false);
        }

        User user = details.getUser();
        UserThread thread = ts.findById(threadId).orElseThrow(() -> new NotFoundException("Thread", null));

        return new AuthorizationDecision(!as.hasReplied(thread, user) && user.getRoles().contains(Roles.USER));
    };

    // TODO: Move to a separate class
    private AuthorizationDecision canUpvote(Authentication auth, long answerId) {
        if (auth == null || !(auth.getPrincipal() instanceof WebUserDetails details)) {
            return new AuthorizationDecision(false);
        }

        User user = details.getUser();
        UserAnswer answer = as.findById(answerId).orElseThrow(() -> new NotFoundException("Answer", null));

        return new AuthorizationDecision(!as.hasVoted(answer, user) && user.getRoles().contains(Roles.USER));
    }

    // TODO: Move to a separate class
    private AuthorizationDecision canRemoveUpvote(Authentication auth, long answerId) {
        if (auth == null || !(auth.getPrincipal() instanceof WebUserDetails details)) {
            return new AuthorizationDecision(false);
        }

        User user = details.getUser();
        UserAnswer answer = as.findById(answerId).orElseThrow(() -> new NotFoundException("Answer", null));

        return new AuthorizationDecision(as.hasVoted(answer, user) && user.getRoles().contains(Roles.USER));
    }

    @Override
    protected void configure(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(requests -> requests
                        .requestMatchers("/admin/**").hasAuthority(Roles.ADMIN.toString())
                        .requestMatchers("/createThread").hasAuthority(Roles.USER.toString())
                        .requestMatchers(HttpMethod.POST, "/thread/{id}/reportThread")
                        .hasAuthority(Roles.USER.toString())
                        .requestMatchers(HttpMethod.POST, "/thread/{id}/answer/{id}/reportAnswer")
                        .hasAuthority(Roles.USER.toString())
                        .requestMatchers(HttpMethod.POST, "/thread/{id}/selectAnswer")
                        .access((authentication, context) -> ownsThread(authentication.get(),
                                Long.parseLong(context.getVariables().get("id"))))
                        .requestMatchers(HttpMethod.POST, "/thread/{id}/postAnswer")
                        .access((authentication, context) -> canReplyThread(authentication.get(),
                                Long.parseLong(context.getVariables().get("id"))))
                        .requestMatchers("/thread/{threadId}/upvote/{id}")
                        .access((authentication, context) -> canUpvote(authentication.get(),
                                Long.parseLong(context.getVariables().get("id"))))
                        .requestMatchers("/thread/{threadId}/remove-upvote/{id}")
                        .access((authentication, context) -> canRemoveUpvote(authentication.get(),
                                Long.parseLong(context.getVariables().get("id"))))
                        .requestMatchers("/thread/{id}/close")
                        .access((authentication, context) -> ownsThread(authentication.get(),
                                Long.parseLong(context.getVariables().get("id"))))
                        .requestMatchers("/thread/{id}/delete")
                        .access((authentication, context) -> ownsThread(authentication.get(),
                                Long.parseLong(context.getVariables().get("id"))))
                        .requestMatchers(HttpMethod.POST, "/user/{username}/**")
                        .access((authentication, context) -> ownsProfile(authentication.get(),
                                context.getVariables().get("username")))
                        .requestMatchers("/logout").authenticated()
                        .requestMatchers("/admin/**").hasAuthority(Roles.ADMIN.toString())
                        .requestMatchers("/admin/users/makeAdmin").hasAuthority(Roles.ROOT_ADMIN.toString())
                        .requestMatchers("/admin/users/removeAdmin").hasAuthority(Roles.ROOT_ADMIN.toString())
                        .requestMatchers(HttpMethod.POST, "/api/**").permitAll()
                        .requestMatchers("/", "/tags", "/search", "/api/images/**", "/user/**").permitAll())
                .formLogin(login -> login
                        .usernameParameter("email")
                        .passwordParameter("password")
                        .loginPage("/login")
                        .defaultSuccessUrl("/"))
                .userDetailsService(userDetailsService)
                .rememberMe(me -> me
                        .rememberMeParameter("remember_me")
                        .userDetailsService(userDetailsService)
                        .key(env.getProperty("security.rememberme.key"))
                        .tokenValiditySeconds((int) TimeUnit.DAYS.toSeconds(30)))
                .exceptionHandling(handling -> handling
                        .accessDeniedPage("/error403"))
                .csrf(csrf -> csrf.disable());
    }
}
