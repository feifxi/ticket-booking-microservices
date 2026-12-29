package com.ticketing.catalog.web;

import com.ticketing.catalog.EventNotFoundException;
import com.ticketing.catalog.domain.InvalidEventException;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** Errors are returned as RFC 9457 problem details. */
@RestControllerAdvice
class CatalogExceptionHandler {

    @ExceptionHandler
    ProblemDetail handle(EventNotFoundException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler
    ProblemDetail handle(InvalidEventException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, e.getMessage());
    }
}
