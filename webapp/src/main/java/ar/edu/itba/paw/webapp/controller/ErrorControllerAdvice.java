package ar.edu.itba.paw.webapp.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.NoHandlerFoundException;

import java.net.http.HttpConnectTimeoutException;
import java.nio.file.AccessDeniedException;

@ControllerAdvice
public class ErrorControllerAdvice {
    @ExceptionHandler(NoHandlerFoundException.class)
    public ModelAndView handle404Exception() {
        ModelAndView mav = new ModelAndView("404");
        return mav;
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ModelAndView handle403Exception() {
        ModelAndView mav = new ModelAndView("403");
        return mav;
    }

    @ResponseStatus(HttpStatus.METHOD_NOT_ALLOWED)
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ModelAndView handle405Exception() {
        ModelAndView mav = new ModelAndView("405");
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
        ModelAndView mav = new ModelAndView("500");
        return mav;
    }
}
