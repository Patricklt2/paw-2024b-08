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
                .sessionManagement(management -> management
                        .invalidSessionUrl("/login"))
                .authorizeHttpRequests(requests -> requests
                        // TODO: Change variables to corresponding ones
                        //.requestMatchers("/createThread").hasRole("USER")
                        // TODO: remove comment on code above this once I finish refactoring the jsps
                        //.requestMatchers(HttpMethod.POST, "/thread/**")
                        //.hasRole("USER")
                        // TODO: remove comment on code above this once I finish refactoring the jsps
                        // .requestMatchers("/admin").hasRole("ADMIN")
                        // .requestMatchers(HttpMethod.POST, "/api/**").permitAll()
                        .requestMatchers("/").permitAll())
                .formLogin(login -> login
                        // TODO: Change variables to corresponding ones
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
