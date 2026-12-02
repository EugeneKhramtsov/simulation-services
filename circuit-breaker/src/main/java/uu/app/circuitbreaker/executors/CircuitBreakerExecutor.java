package uu.app.circuitbreaker.executors;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import uu.app.circuitbreaker.CircuitBreaker;
import uu.app.circuitbreaker.Permission;
import uu.app.circuitbreaker.exceptions.CallNotPermittedException;
import uu.app.circuitbreaker.exceptions.CircuitBreakerFailureClassifier;
import uu.app.circuitbreaker.properties.CircuitBreakerProperties;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

@Service
@RequiredArgsConstructor
public class CircuitBreakerExecutor {

    private final CircuitBreakerProperties properties;
    private final CircuitBreakerFailureClassifier failureClassifier;

    private final Map<String, CircuitBreaker> circuitBreakers = new ConcurrentHashMap<>();

    public <R> R execute(String name, Supplier<R> supplier) throws CallNotPermittedException {

        CircuitBreaker circuitBreaker = circuitBreakers.computeIfAbsent(name, key -> new CircuitBreaker(properties));

        Permission permission = circuitBreaker.acquirePermission();

        if (permission == Permission.DENIED) {
            throw new CallNotPermittedException("Circuit breaker is OPEN for instance " + name);
        }

        try {
            R result = supplier.get();

            circuitBreaker.onSuccess(permission);

            return result;
        } catch (RuntimeException exception) {

            if (failureClassifier.isFailure(exception)) {
                circuitBreaker.onFailure(permission);
            } else {
                circuitBreaker.onIgnored(permission);
            }

            throw exception;
        }
    }
}