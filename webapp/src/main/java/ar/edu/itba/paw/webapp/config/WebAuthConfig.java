package ar.edu.itba.paw.webapp.config;

import java.util.concurrent.TimeUnit;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.builders.WebSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import ar.edu.itba.paw.models.Roles;
import ar.edu.itba.paw.webapp.config.auth.WebUserAuthDecision;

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
    private WebUserAuthDecision ad;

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

    @Override
    protected void configure(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(requests -> requests
                        .requestMatchers("/admin/**").hasAuthority(Roles.Type.ADMIN.toString())
                        .requestMatchers("/createThread").access((a, c) -> ad.isValidated(a.get()))
                        .requestMatchers(HttpMethod.POST, "/thread/{id}/reportThread")
                        .access((a, c) -> ad.isValidated(a.get()))
                        .requestMatchers(HttpMethod.POST, "/thread/{id}/answer/{id}/reportAnswer")
                        .access((a, c) -> ad.isValidated(a.get()))
                        .requestMatchers(HttpMethod.POST, "/thread/{id}/selectAnswer")
                        .access((authentication, context) -> ad.ownsThread(authentication.get(),
                                Long.parseLong(context.getVariables().get("id"))))
                        .requestMatchers(HttpMethod.POST, "/thread/{id}/postAnswer")
                        .access((authentication, context) -> ad.canReplyThread(authentication.get(),
                                Long.parseLong(context.getVariables().get("id"))))
                        .requestMatchers("/thread/{threadId}/upvote/{id}")
                        .access((authentication, context) -> ad.canUpvote(authentication.get(),
                                Long.parseLong(context.getVariables().get("id"))))
                        .requestMatchers("/thread/{threadId}/remove-upvote/{id}")
                        .access((authentication, context) -> ad.canRemoveUpvote(authentication.get(),
                                Long.parseLong(context.getVariables().get("id"))))
                        .requestMatchers("/thread/{id}/close")
                        .access((authentication, context) -> ad.ownsThread(authentication.get(),
                                Long.parseLong(context.getVariables().get("id"))))
                        .requestMatchers("/thread/{id}/delete")
                        .access((authentication, context) -> ad.ownsThread(authentication.get(),
                                Long.parseLong(context.getVariables().get("id"))))
                        .requestMatchers(HttpMethod.POST, "/user/{username}/**")
                        .access((authentication, context) -> ad.ownsProfile(authentication.get(),
                                context.getVariables().get("username")))
                        .requestMatchers("/logout").authenticated()
                        .requestMatchers("/community/*").hasAuthority(Roles.Type.ADMIN.toString())
                        .requestMatchers("/admin/**").hasAuthority(Roles.Type.ADMIN.toString())
                        .requestMatchers("/admin/users/makeAdmin").hasAuthority(Roles.Type.ROOT_ADMIN.toString())
                        .requestMatchers("/admin/users/removeAdmin").hasAuthority(Roles.Type.ROOT_ADMIN.toString())
                        .requestMatchers(HttpMethod.POST, "/api/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/", "/tags", "/search", "/api/images/**", "/user/**",
                                "/banned")
                        .permitAll())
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
                        .accessDeniedPage("/403"))
                .csrf(csrf -> csrf.disable());
    }
}
