package ar.edu.itba.paw.webapp.config.auth;

import java.util.Collection;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;

import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.services.UserService;

@Component
public class WebUserDetailsService implements org.springframework.security.core.userdetails.UserDetailsService {
    private final UserService us;

    @Autowired
    public WebUserDetailsService(final UserService us) {
        this.us = us;
    }

    @Override
    public org.springframework.security.core.userdetails.UserDetails loadUserByUsername(String email)
            throws UsernameNotFoundException {
        User user = us.findByEmail(email).orElseThrow(() -> new UsernameNotFoundException("User not found"));
        String pswd = us.getPasswordHash(user).orElseThrow(() -> new UsernameNotFoundException("User not found"));

        Collection<SimpleGrantedAuthority> authorities = user.getRoles().stream()
                .map(Object::toString).map(SimpleGrantedAuthority::new).collect(Collectors.toSet());

        return new WebUserDetails(user, pswd, authorities);
    }
}
