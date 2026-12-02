package uu.app.circuitbreaker.exceptions;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientResponseException;

import java.io.IOException;

@Component
public class CircuitBreakerFailureClassifier {

    public boolean isFailure(Throwable exception) {

        Throwable current = exception;

        while (current != null) {

            // HTTP response errors
            if (current instanceof RestClientResponseException response) {
                return response.getStatusCode().is5xxServerError();
            }

            // Network and I/O errors
            if (current instanceof IOException) {
                return true;
            }

            current = current.getCause();
        }

        return false;
    }
}
