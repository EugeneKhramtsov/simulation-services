package uu.app.circuitbreaker;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import uu.app.circuitbreaker.properties.CircuitBreakerProperties;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class CircuitBreakerTest {

    private CircuitBreakerProperties properties;
    private CircuitBreaker circuitBreaker;

    @BeforeEach
    void setUp() {
        properties = mock(CircuitBreakerProperties.class);

        when(properties.getErrorThresholdCount()).thenReturn(2);
        when(properties.getWaitDurationInOpenStateMs()).thenReturn(60_000L);

        circuitBreaker = new CircuitBreaker(properties);
    }

    @Test
    void successfulRequestWhileClosedShouldKeepCircuitClosed() {
        // Given
        Permission permission = circuitBreaker.acquirePermission();

        // When
        circuitBreaker.onSuccess(permission);

        // Then
        assertEquals(
                Permission.CLOSED_CALL,
                circuitBreaker.acquirePermission()
        );

        assertTrue(circuitBreaker.isClosed());
        assertFalse(circuitBreaker.isOpen());
        assertFalse(circuitBreaker.isHalfOpen());
    }

    @Test
    void reachingFailureThresholdShouldOpenCircuit() {
        // Given
        Permission permission = circuitBreaker.acquirePermission();

        // When
        circuitBreaker.onFailure(permission);
        circuitBreaker.onFailure(permission);

        // Then
        assertTrue(circuitBreaker.isOpen());
        assertFalse(circuitBreaker.isClosed());
        assertFalse(circuitBreaker.isHalfOpen());
    }

    @Test
    void requestWhileOpenBeforeTimeoutShouldBeRejected() {
        // Given
        openCircuit();

        // When
        Permission permission = circuitBreaker.acquirePermission();

        // Then
        assertEquals(Permission.DENIED, permission);
        assertTrue(circuitBreaker.isOpen());
    }

    @Test
    void openTimeoutExpiresShouldAllowHalfOpenProbe() {
        // Given
        when(properties.getWaitDurationInOpenStateMs()).thenReturn(0L);

        openCircuit();

        // When
        Permission permission = circuitBreaker.acquirePermission();

        // Then
        assertEquals(Permission.HALF_OPEN_PROBE, permission);
        assertTrue(circuitBreaker.isHalfOpen());
    }

    @Test
    void successfulHalfOpenProbeShouldCloseCircuit() {
        // Given
        Permission probePermission = openCircuitAndAcquireProbe();

        // When
        circuitBreaker.onSuccess(probePermission);

        // Then
        assertTrue(circuitBreaker.isClosed());
        assertFalse(circuitBreaker.isOpen());
        assertFalse(circuitBreaker.isHalfOpen());

        assertEquals(
                Permission.CLOSED_CALL,
                circuitBreaker.acquirePermission()
        );
    }

    @Test
    void failedHalfOpenProbeShouldReopenCircuit() {
        // Given
        Permission probePermission = openCircuitAndAcquireProbe();
        when(properties.getWaitDurationInOpenStateMs()).thenReturn(10000L);

        // When
        circuitBreaker.onFailure(probePermission);

        // Then
        assertTrue(circuitBreaker.isOpen());
        assertFalse(circuitBreaker.isClosed());
        assertFalse(circuitBreaker.isHalfOpen());

        assertEquals(
                Permission.DENIED,
                circuitBreaker.acquirePermission()
        );
    }

    @Test
    void onlyOneHalfOpenProbeShouldBePermitted() {
        // Given
        when(properties.getWaitDurationInOpenStateMs()).thenReturn(0L);
        openCircuit();

        // When
        Permission firstPermission = circuitBreaker.acquirePermission();
        Permission secondPermission = circuitBreaker.acquirePermission();

        // Then
        assertEquals(
                Permission.HALF_OPEN_PROBE,
                firstPermission
        );

        assertEquals(
                Permission.DENIED,
                secondPermission
        );

        assertTrue(circuitBreaker.isHalfOpen());
    }

    private void openCircuit() {
        Permission permission = circuitBreaker.acquirePermission();

        circuitBreaker.onFailure(permission);
        circuitBreaker.onFailure(permission);

        assertTrue(circuitBreaker.isOpen());
    }

    private Permission openCircuitAndAcquireProbe() {
        when(properties.getWaitDurationInOpenStateMs()).thenReturn(0L);

        openCircuit();

        Permission permission = circuitBreaker.acquirePermission();

        assertEquals(Permission.HALF_OPEN_PROBE, permission);

        return permission;
    }
}