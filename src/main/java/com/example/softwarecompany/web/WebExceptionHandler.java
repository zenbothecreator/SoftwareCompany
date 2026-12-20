package com.example.softwarecompany.web;

import com.example.softwarecompany.exception.BusinessException;
import com.example.softwarecompany.exception.EntityNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.support.RequestContextUtils;

@ControllerAdvice(basePackages = "com.example.softwarecompany.web")
public class WebExceptionHandler {
    @ExceptionHandler(EntityNotFoundException.class)
    public ModelAndView notFound(EntityNotFoundException e) {
        return errorPage(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler({MethodArgumentTypeMismatchException.class, IllegalArgumentException.class})
    public ModelAndView badRequest(Exception e) {
        return errorPage(HttpStatus.BAD_REQUEST, "The request contains an invalid value");
    }

    @ExceptionHandler(BusinessException.class)
    public String businessRuleViolated(BusinessException e, HttpServletRequest request) {
        RequestContextUtils.getOutputFlashMap(request).put("error", e.getMessage());
        return "redirect:" + WebUtils.backUrl(request, "/");
    }

    private ModelAndView errorPage(HttpStatus status, String message) {
        ModelAndView mav = new ModelAndView("error");
        mav.setStatus(status);
        mav.addObject("status", status.value());
        mav.addObject("error", status.getReasonPhrase());
        mav.addObject("message", message);
        return mav;
    }
}
