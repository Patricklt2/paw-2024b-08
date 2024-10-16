package ar.edu.itba.paw.webapp.config.auth;

import java.util.Collection;
import java.util.Objects;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;

import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.services.UserService;

@Component
public class WebUserDetailsService implements UserDetailsService {
    private final UserService us;

    @Autowired
    public WebUserDetailsService(final UserService us) {
        this.us = us;
    }

    @Override
    public WebUserDetails loadUserByUsername(String email)
            throws UsernameNotFoundException {
        User user = us.findByEmail(email);

        if (Objects.isNull(user)) {
            throw new UsernameNotFoundException("User not found");
        }

        String pswd = us.getPasswordHash(user);

        return getWebUserDetails(user, pswd);
    }

    /**
     * Returns a WebUserDetails object with the given user and hash.
     *
     * @param user User object
     * @param hash The hash of the user's password
     * @return WebUserDetails object
     */
    public WebUserDetails getWebUserDetails(User user, String hash) {
        Collection<SimpleGrantedAuthority> authorities = user.getRoles().stream()
                .map(Object::toString).map(SimpleGrantedAuthority::new).collect(Collectors.toSet());

        return new WebUserDetails(user, hash, authorities);
    }
}
