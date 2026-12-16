package com.example.billtracker.auth;

public class InvalidCredentialsException extends RuntimeException {

    // One message for both "unknown email" and "wrong password",
    // so attackers can't find out which emails exist.
    public InvalidCredentialsException() {
        super("Invalid email or password");
    }
}
