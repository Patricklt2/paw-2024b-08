package ar.edu.itba.paw.webapp.controller;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.ResponseStatus;

import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.models.exceptions.UserAlreadyRepliedException;
import ar.edu.itba.paw.models.exceptions.UserExistsException;
import ar.edu.itba.paw.services.UserService;

@Controller
public class UserController {
    private final UserService us;

    @Autowired
    public UserController(final UserService us) {
        this.us = us;
    }

    @ResponseStatus(HttpStatus.CREATED)
    @RequestMapping(path = "/api/user", method = RequestMethod.POST)
    public @ResponseBody String create(@RequestParam(required = true) String email,
            @RequestBody(required = true) String password) {
        return us.create(email, password).getId().toString();
    }

    @RequestMapping(path = "/api/user/{id:\\d+}", method = RequestMethod.GET)
    public ResponseEntity<String> get(@PathVariable long id) {
        Optional<User> user;
        try {
            user = us.findById(id);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }

        if (!user.isPresent()) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(user.get().getUsername());
    }

    // @RequestMapping(path = "/api/user/{id:\\d+}", method = RequestMethod.DELETE)
    // public ResponseEntity<String> delete(@PathVariable String id) {
    // return ResponseEntity.ok("Deleted " + id);
    // }

    @ExceptionHandler({ UserExistsException.class })
    public ResponseEntity<String> handleUserExists() {
        return ResponseEntity.badRequest().build();
    }

    @ExceptionHandler({ UserAlreadyRepliedException.class })
    public ResponseEntity<String> handleAnswerExists() {
        return ResponseEntity.badRequest().build();
    }
}
