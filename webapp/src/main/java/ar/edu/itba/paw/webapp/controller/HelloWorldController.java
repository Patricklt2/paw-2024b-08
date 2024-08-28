package ar.edu.itba.paw.webapp.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestBody;

@Controller
public class HelloWorldController {
    @RequestMapping(path = "/", method = RequestMethod.GET)
    public ModelAndView index(@RequestParam(required = false, defaultValue = "World") String username) {
        final ModelAndView mav = new ModelAndView("path/index");
        mav.addObject("username", username);
        return mav;
    }

    @RequestMapping(path = "/", method = RequestMethod.POST)
    public ResponseEntity<String> echo(@RequestBody String entity) {
        return ResponseEntity.ok(entity);
    }
}
