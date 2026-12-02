package uu.app.circuitbreaker.properties;

import lombok.Builder;
import lombok.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Value
@Builder
@ConfigurationProperties(prefix = "circuit-breaker")
public class CircuitBreakerProperties {
    Boolean enabled;
    Long waitDurationInOpenStateMs;
    Integer errorThresholdCount;

}
