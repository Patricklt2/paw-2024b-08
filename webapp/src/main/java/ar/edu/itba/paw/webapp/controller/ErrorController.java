package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.services.UserAnswerService;
import ar.edu.itba.paw.services.UserService;
import ar.edu.itba.paw.services.UserThreadService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.NoHandlerFoundException;

import java.net.http.HttpConnectTimeoutException;

@ControllerAdvice
public class ErrorController {
    private final UserThreadService uTS;
    private final UserAnswerService uAS;

    private static Logger log = LoggerFactory.getLogger(ErrorController.class);

    @Autowired
    public ErrorController(UserThreadService userThreadService, UserAnswerService userAnswerService, UserService userService) {
        this.uTS = userThreadService;
        this.uAS = userAnswerService;
    }

    @ResponseStatus(HttpStatus.NOT_FOUND)
    @ExceptionHandler(NoHandlerFoundException.class)
    public ModelAndView handle404Exception() {
        ModelAndView mav = new ModelAndView("404");
        return mav;
    }

    @ResponseStatus(HttpStatus.FORBIDDEN)
    @ExceptionHandler(HttpClientErrorException.Forbidden.class)
    public ModelAndView handle403Exception() {
        ModelAndView mav = new ModelAndView("403");
        return mav;
    }

    @ResponseStatus(HttpStatus.METHOD_NOT_ALLOWED)
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ModelAndView handle405Exception() {
        ModelAndView mav = null;
        //mav = new ModelAndView("405");
        return mav;
    }

    @ExceptionHandler(HttpConnectTimeoutException.class)
    public ModelAndView handle408Exception() {
        ModelAndView mav = new ModelAndView("408");
        return mav;
    }

    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    @ExceptionHandler(Exception.class)
    public ModelAndView handle500Exception() {
        ModelAndView mav = null;
        //mav = new ModelAndView("500");
        return mav;
    }
}