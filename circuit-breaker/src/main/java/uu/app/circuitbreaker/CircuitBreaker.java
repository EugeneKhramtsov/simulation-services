package uu.app.circuitbreaker;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import uu.app.circuitbreaker.properties.CircuitBreakerProperties;

@Slf4j
@RequiredArgsConstructor
public class CircuitBreaker {

    private final CircuitBreakerProperties properties;

    private State state = State.CLOSED;

    private int errorsCount;

    private long openUntilNanos;

    private boolean halfOpenProbeInProgress;

    public synchronized Permission acquirePermission() {
        if (state == State.OPEN) {
            if (System.nanoTime() < openUntilNanos) {
                return Permission.DENIED;
            }

            state = State.HALF_OPEN;
            halfOpenProbeInProgress = false;
        }

        if (state == State.HALF_OPEN) {
            if (halfOpenProbeInProgress) {
                return Permission.DENIED;
            }

            halfOpenProbeInProgress = true;
            return Permission.HALF_OPEN_PROBE;
        }

        return Permission.CLOSED_CALL;
    }

    public synchronized void onSuccess(Permission permission) {
        if (permission == Permission.HALF_OPEN_PROBE && state == State.HALF_OPEN) {

            state = State.CLOSED;
            errorsCount = 0;
            halfOpenProbeInProgress = false;

            log.info("Circuit breaker transitioned to CLOSED");
        }
    }

    public synchronized void onFailure(Permission permission) {
        if (permission == Permission.DENIED) {
            return;
        }

        if (permission == Permission.HALF_OPEN_PROBE) {
            if (state == State.HALF_OPEN) {
                open();
            }
            return;
        }

        if (state != State.CLOSED) {
            return;
        }

        errorsCount++;

        if (errorsCount >= properties.getErrorThresholdCount()) {
            open();
        }
    }

    public synchronized void onIgnored(Permission permission) {
        if (permission == Permission.HALF_OPEN_PROBE && state == State.HALF_OPEN) {

            state = State.CLOSED;
            errorsCount = 0;
            halfOpenProbeInProgress = false;

            log.info("Circuit breaker transitioned to CLOSED");
        }
    }

    private void open() {
        state = State.OPEN;
        errorsCount = 0;
        halfOpenProbeInProgress = false;

        openUntilNanos = System.nanoTime() + properties.getWaitDurationInOpenStateMs() * 1_000_000L;

        log.info("Circuit breaker transitioned to OPEN");
    }

    public synchronized boolean isOpen() {
        return state == State.OPEN;
    }

    public synchronized boolean isHalfOpen() {
        return state == State.HALF_OPEN;
    }

    public synchronized boolean isClosed() {
        return state == State.CLOSED;
    }

    enum State {
        CLOSED,
        OPEN,
        HALF_OPEN
    }
}
