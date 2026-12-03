package uu.app.circuitbreaker.exceptions;

public class CallNotPermittedException extends Exception {

    public CallNotPermittedException(String message) {
        super(message);
    }
}
