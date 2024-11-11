package ar.edu.itba.paw.webapp.config;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;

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
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.filter.GenericFilterBean;

import ar.edu.itba.paw.models.Roles;
import ar.edu.itba.paw.models.exceptions.*;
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
        web.ignoring().requestMatchers("/css/**", "/js/**", "/resources/**", "/400", "/403", "/404", "/405", "/408",
                "/500");
    }

    @Override
    protected void configure(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(requests -> requests
                        .requestMatchers("/createThread").access((a, c) -> ad.isValidated(a.get()))
                        .requestMatchers(HttpMethod.GET, "/thread/{id}")
                        .access((authentication, context) -> ad.canSeeThread(
                                Long.parseLong(context.getVariables().get("id"))))
                        .requestMatchers(HttpMethod.POST, "/thread/{threadId}/answer/{answerId}")
                        .access((authentication, context) -> ad.canSelectAnswer(authentication.get(),
                                Long.parseLong(context.getVariables().get("threadId")),
                                Long.parseLong(context.getVariables().get("answerId"))))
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
                        .requestMatchers(HttpMethod.POST, "/thread/{id}/reportThread")
                        .access((a, c) -> ad.canReportThread(a.get(), Long.parseLong(c.getVariables().get("id"))))
                        .requestMatchers(HttpMethod.GET, "/thread/{threadId}/answer/{answerId}")
                        .access((a, c) -> ad.canSeeAnswer(
                                Long.parseLong(c.getVariables().get("threadId")),
                                Long.parseLong(c.getVariables().get("answerId"))))
                        .requestMatchers(HttpMethod.POST, "/thread/{threadId}/answer/{answerId}/postAnswer")
                        .access((a, c) -> ad.canReplyAnswer(a.get(),
                                Long.parseLong(c.getVariables().get("threadId")),
                                Long.parseLong(c.getVariables().get("answerId"))))
                        .requestMatchers(HttpMethod.POST, "/thread/{id}/answer/{answerId}/reportAnswer")
                        .access((a, c) -> ad.canReportAnswer(a.get(), Long.parseLong(c.getVariables().get("answerId"))))
                        .requestMatchers(HttpMethod.GET, "/user/{username}/**")
                        .access((authentication, context) -> ad.usernameExists(context.getVariables().get("username")))
                        .requestMatchers(HttpMethod.POST, "/user/{username}/**")
                        .access((authentication, context) -> ad.ownsProfile(authentication.get(),
                                context.getVariables().get("username")))
                        .requestMatchers("/createThread/{name}")
                        .access((a, c) -> ad.canPostInCommunity(a.get(), c.getVariables().get("name")))
                        .requestMatchers("/community/create").hasAuthority(Roles.Type.ADMIN.toString())
                        .requestMatchers("/community/{name}/createThread")
                        .access((a, c) -> ad.canPostInCommunity(a.get(), c.getVariables().get("name")))
                        .requestMatchers("/community/{community}/articles/create")
                        .access((a, c) -> ad.canPostInCommunity(a.get(), c.getVariables().get("community")))
                        .requestMatchers("/community/{community}/articles/{id}")
                        .access((a, c) -> ad.canSeeArticle(c.getVariables().get("community"),
                                Long.parseLong(c.getVariables().get("id"))))
                        .requestMatchers("/community/{community}/articles/{articleId}/report")
                        .access((a, c) -> ad.canReportArticle(a.get(),
                                Long.parseLong(c.getVariables().get("articleId")), c.getVariables().get("community")))
                        .requestMatchers("/community/{community}/articles/{articleId}/delete")
                        .access((a, c) -> ad.canDeleteArticle(a.get(),
                                Long.parseLong(c.getVariables().get("articleId")), c.getVariables().get("community")))
                        .requestMatchers(HttpMethod.POST, "/community/{name}/follow")
                        .access((authentication, context) -> ad.canFollowCommunity(authentication.get(),
                                context.getVariables().get("name")))
                        .requestMatchers(HttpMethod.POST, "/community/{name}/unfollow")
                        .access((authentication, context) -> ad.canUnfollowCommunity(authentication.get(),
                                context.getVariables().get("name")))
                        .requestMatchers(HttpMethod.POST, "/community/{name}/close")
                        .access((authentication, context) -> ad.canCloseCommunity(authentication.get(),
                                context.getVariables().get("name")))
                        .requestMatchers(HttpMethod.GET, "/community/{community}/**")
                        .access((a, c) -> ad.canSeeCommunity(c.getVariables().get("community")))
                        .requestMatchers("/user").hasAuthority(Roles.Type.USER.toString())
                        .requestMatchers("/logout").authenticated()
                        .requestMatchers("/admin/**").hasAuthority(Roles.Type.ADMIN.toString())
                        .requestMatchers("/admin/users/makeAdmin").hasAuthority(Roles.Type.ROOT_ADMIN.toString())
                        .requestMatchers("/admin/users/removeAdmin").hasAuthority(Roles.Type.ROOT_ADMIN.toString())
                        .requestMatchers("/admin/{username}/reports/**")
                        .access((authentication, context) -> ad.usernameExists(context.getVariables().get("username")))
                        .requestMatchers(HttpMethod.POST, "/api/**").permitAll())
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
                .csrf(csrf -> csrf.disable())
                .addFilterBefore(new DecisionExceptionHandler(), UsernamePasswordAuthenticationFilter.class);
    }

    private class DecisionExceptionHandler extends GenericFilterBean {
        @Override
        public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
                throws IOException, ServletException {
            try {
                chain.doFilter(req, res);
            } catch (NotFoundException e) {
                req.getRequestDispatcher("/404").forward(req, res);
            } catch (InvalidAttachmentTypeException | TagExistsException | TagHierarchyException
                    | UserAlreadyRepliedException | UserAlreadyVotedException | UserExistsException e) {
                req.getRequestDispatcher("/400").forward(req, res);
            } catch (UserNotVerifiedException e) {
                req.getRequestDispatcher("/unverified").forward(req, res);
            }
        }
    }
}
