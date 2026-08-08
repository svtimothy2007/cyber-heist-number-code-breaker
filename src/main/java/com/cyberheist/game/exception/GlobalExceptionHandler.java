package com.cyberheist.game.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.ModelAndView;

/**
 * Centralised error handling so that no stack trace ever reaches the
 * client. Known business exceptions are shown as friendly cyberpunk-themed
 * error pages; anything unexpected falls back to a generic 500 page while
 * the real cause is logged server-side only.
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(GameException.class)
    public ModelAndView handleGameException(GameException ex, HttpServletRequest request) {
        log.warn("Game exception on {}: {}", request.getRequestURI(), ex.getMessage());
        ModelAndView mav = new ModelAndView("error");
        mav.addObject("errorTitle", "MISSION ERROR");
        mav.addObject("errorMessage", ex.getMessage());
        return mav;
    }

    @ExceptionHandler(RegistrationException.class)
    public ModelAndView handleRegistrationException(RegistrationException ex, HttpServletRequest request) {
        ModelAndView mav = new ModelAndView("error");
        mav.addObject("errorTitle", "ACCESS DENIED");
        mav.addObject("errorMessage", ex.getMessage());
        return mav;
    }

    @ExceptionHandler(Exception.class)
    public ModelAndView handleGeneric(Exception ex, HttpServletRequest request) {
        log.error("Unhandled exception on {}", request.getRequestURI(), ex);
        ModelAndView mav = new ModelAndView("error");
        mav.addObject("errorTitle", "SYSTEM FAILURE");
        mav.addObject("errorMessage", "An unexpected error occurred in the mainframe. Our engineers have been notified.");
        return mav;
    }
}
