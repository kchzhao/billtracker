package com.example.billtracker.bill;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
/*
@RestControllerAdvice applies to every controller in the app.
@ExceptionHandler(NotFoundException.class) means: whenever this exception is thrown anywhere,
 run this method and use its result as the response.
ProblemDetail is Spring’s standard error format, with a status and a detail message.
The three handlers map exceptions to HTTP status codes:
NotFoundException gives 404
IllegalStateException gives 409 Conflict (for example, paying a completed bill)
MethodArgumentNotValidException gives 400, with a map of field name to error message
Without this class, clients would get an unhelpful 500 error.
One weakness: it catches every IllegalStateException in the app, including ones thrown by libraries.
A better design is a custom exception such as BillAlreadyPaidException. That is a good small improvement
to make yourself later.
 */
/** Turns exceptions into clean JSON error responses (RFC 7807 "problem details"). */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(NotFoundException.class)
    public ProblemDetail notFound(NotFoundException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(IllegalStateException.class)
    public ProblemDetail conflict(IllegalStateException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail invalid(MethodArgumentNotValidException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Validation failed");
        Map<String, String> errors = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(e -> errors.put(e.getField(), e.getDefaultMessage()));
        problem.setProperty("errors", errors);
        return problem;
    }
}
