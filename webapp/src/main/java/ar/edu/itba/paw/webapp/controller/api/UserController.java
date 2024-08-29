package ar.edu.itba.paw.webapp.controller.api;

import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.models.exceptions.UserExists;
import ar.edu.itba.paw.services.UserService;

@Controller
public class UserController {
    private final UserService us;

    @Autowired
    public UserController(final UserService us) {
        this.us = us;
    }

    @RequestMapping(path = "/api/user", method = RequestMethod.POST)
    public ResponseEntity<Long> create(@RequestBody Map<String, String> entity) {
        if (!entity.containsKey("email") || !entity.containsKey("password")) {
            return ResponseEntity.badRequest().build();
        }

        User user;
        try {
            user = us.create(entity.get("email"), entity.get("password"));
        } catch (UserExists e) {
            return ResponseEntity.badRequest().build();
        }

        return ResponseEntity.ok(user.getId());
    }

    @RequestMapping(path = "/api/user/{id}", method = RequestMethod.GET)
    public ResponseEntity<String> get(@PathVariable Long id) {
        Optional<User> user;
        try {
            user = us.findByID(id);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }

        if (!user.isPresent()) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(user.get().getUsername());
    }

    // @RequestMapping(path = "/api/user/{id}", method = RequestMethod.DELETE)
    // public ResponseEntity<String> delete(@PathVariable String id) {
    // return ResponseEntity.ok("Deleted " + id);
    // }
}
