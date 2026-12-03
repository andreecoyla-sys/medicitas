package com.medicitas.infrastructure.adapter.in.web;

import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.ModelAndView;

@ControllerAdvice(assignableTypes = WebController.class)
public class WebExceptionHandler {
    @ExceptionHandler(DataAccessResourceFailureException.class)
    public ModelAndView baseDatosNoDisponible() { ModelAndView view=new ModelAndView("database-unavailable"); view.setStatus(HttpStatus.SERVICE_UNAVAILABLE); return view; }
}
