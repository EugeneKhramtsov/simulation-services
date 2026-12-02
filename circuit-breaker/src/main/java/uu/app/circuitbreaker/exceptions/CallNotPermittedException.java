package uu.app.circuitbreaker.exceptions;

public class CallNotPermittedException extends RuntimeException {

    public CallNotPermittedException(String message) {
        super(message);
    }
}
