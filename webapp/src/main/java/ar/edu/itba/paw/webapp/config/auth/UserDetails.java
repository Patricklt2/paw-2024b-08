package ar.edu.itba.paw.webapp.config.auth;

import java.util.Collection;

import org.springframework.security.core.GrantedAuthority;

import ar.edu.itba.paw.models.User;

public class UserDetails extends org.springframework.security.core.userdetails.User {
    private final User user;

    public UserDetails(User user, String password, Collection<? extends GrantedAuthority> authorities) {
        super(user.getEmail(), password, authorities);
        this.user = user;
    }

    public User getUser() {
        return user;
    }
}
