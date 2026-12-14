package com.example.billtracker.bill;

/*
NotFoundException.java
It extends RuntimeException, an unchecked exception, so methods don’t need throws clauses.
Spring’s convention is to throw it from the service layer and let the handler translate it.
Check question: if you call POST /api/bills/1/pay on a one-time bill (repeatRule NONE) that has
 already been paid, what HTTP status do you get, and which classes are involved in producing it?
 Trace it through the code, then I’ll confirm and we’ll do Part 4, the service and configuration.
 */
public class NotFoundException extends RuntimeException {

    public NotFoundException(String message) {
        super(message);
    }
}
