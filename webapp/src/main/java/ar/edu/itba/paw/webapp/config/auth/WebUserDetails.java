package ar.edu.itba.paw.webapp.config.auth;

import java.util.Collection;

import org.springframework.security.core.GrantedAuthority;

import ar.edu.itba.paw.models.User;

public class WebUserDetails extends org.springframework.security.core.userdetails.User {
    private final User user;

    public WebUserDetails(User user, String password, Collection<? extends GrantedAuthority> authorities) {
        super(user.getEmail(), password, user.isUser(), true, true, !user.isBlocked(), authorities);
        this.user = user;
    }

    public User getUser() {
        return user;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;

        if (!(o instanceof WebUserDetails other))
            return false;

        return user.equals(other.user);
    }

    @Override
    public int hashCode() {
        return user.hashCode();
    }
}
