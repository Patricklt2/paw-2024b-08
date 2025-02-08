package ar.edu.itba.paw.webapp.controller.old;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

@Controller
public class ErrorController {
    @RequestMapping("/400")
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ModelAndView badRequest() {
        return new ModelAndView("400");
    }

    @RequestMapping("/403")
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public ModelAndView forbidden() {
        return new ModelAndView("403");
    }

    @RequestMapping("/unverified")
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public ModelAndView unverified() {
        return new ModelAndView("notVerified");
    }

    @RequestMapping("/404")
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ModelAndView notFound() {
        return new ModelAndView("404");
    }

    @RequestMapping("/405")
    @ResponseStatus(HttpStatus.METHOD_NOT_ALLOWED)
    public ModelAndView notAllowed() {
        return new ModelAndView("405");
    }

    @RequestMapping("/408")
    @ResponseStatus(HttpStatus.REQUEST_TIMEOUT)
    public ModelAndView timeout() {
        return new ModelAndView("408");
    }

    @RequestMapping("/500")
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ModelAndView unhandledException() {
        return new ModelAndView("500");
    }
}
