package ar.edu.itba.paw.webapp.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.NoHandlerFoundException;

import java.net.http.HttpConnectTimeoutException;
import java.nio.file.AccessDeniedException;

import ar.edu.itba.paw.models.exceptions.*;

@ControllerAdvice
public class ErrorControllerAdvice {
    @RequestMapping("/400")
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler({
            IllegalArgumentException.class,
            InvalidAttachmentTypeException.class,
            TagExistsException.class,
            TagHierarchyException.class,
            UserAlreadyRepliedException.class,
            UserAlreadyVotedException.class,
            UserExistsException.class
    })
    public ModelAndView badRequest() {
        return new ModelAndView("400");
    }

    @RequestMapping("/403")
    @ResponseStatus(HttpStatus.FORBIDDEN)
    @ExceptionHandler(AccessDeniedException.class)
    public ModelAndView forbidden() {
        return new ModelAndView("403");
    }

    @RequestMapping("/unverified")
    @ResponseStatus(HttpStatus.FORBIDDEN)
    @ExceptionHandler(UserNotVerifiedException.class)
    public ModelAndView unverified() {
        return new ModelAndView("notVerified");
    }

    @RequestMapping("/404")
    @ResponseStatus(HttpStatus.NOT_FOUND)
    @ExceptionHandler({
            NoHandlerFoundException.class,
            NotFoundException.class
    })
    public ModelAndView notFound() {
        return new ModelAndView("404");
    }

    @RequestMapping("/405")
    @ResponseStatus(HttpStatus.METHOD_NOT_ALLOWED)
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ModelAndView notAllowed() {
        return new ModelAndView("405");
    }

    @RequestMapping("/408")
    @ResponseStatus(HttpStatus.REQUEST_TIMEOUT)
    @ExceptionHandler(HttpConnectTimeoutException.class)
    public ModelAndView timeout() {
        return new ModelAndView("408");
    }

    @RequestMapping("/500")
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    @ExceptionHandler(Exception.class)
    public ModelAndView unhandledException() {
        return new ModelAndView("500");
    }
}
