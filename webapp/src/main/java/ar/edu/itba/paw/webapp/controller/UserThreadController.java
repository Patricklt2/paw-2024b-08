package ar.edu.itba.paw.webapp.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

@Controller
public class UserThreadController {
    @RequestMapping(path = "/api/thread", method = RequestMethod.POST)
    public ResponseEntity<String> create(@RequestBody String entity) {
        return ResponseEntity.ok("Pong");
    }

    @RequestMapping(path = "/api/thread/{id}", method = RequestMethod.DELETE)
    public ResponseEntity<String> delete(@PathVariable String id) {
        return ResponseEntity.ok("Deleted " + id);
    }
}
