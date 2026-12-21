package com.surya.quoteflow.web;

import com.surya.quoteflow.domain.InvalidStatusTransitionException;
import com.surya.quoteflow.service.QuoteNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.net.URI;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Errors are returned as RFC 9457 problem details
 * (application/problem+json) so clients get one consistent shape.
 */
@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(QuoteNotFoundException.class)
    public ProblemDetail handleNotFound(QuoteNotFoundException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        problem.setTitle("Quote not found");
        problem.setType(URI.create("https://quoteflow.example/problems/quote-not-found"));
        return problem;
    }

    @ExceptionHandler(InvalidStatusTransitionException.class)
    public ProblemDetail handleInvalidTransition(InvalidStatusTransitionException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
        problem.setTitle("Invalid status transition");
        problem.setType(URI.create("https://quoteflow.example/problems/invalid-status-transition"));
        problem.setProperty("fromStatus", ex.getFrom().name());
        problem.setProperty("toStatus", ex.getTo().name());
        problem.setProperty("allowedTransitions",
                ex.getFrom().allowedTransitions().stream().map(Enum::name).toList());
        return problem;
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidation(MethodArgumentNotValidException ex) {
        Map<String, String> fieldErrors = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(error -> fieldErrors.putIfAbsent(error.getField(), error.getDefaultMessage()));

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST, "Request validation failed");
        problem.setTitle("Validation failed");
        problem.setType(URI.create("https://quoteflow.example/problems/validation-failed"));
        problem.setProperty("fieldErrors", fieldErrors);
        return problem;
    }
}
