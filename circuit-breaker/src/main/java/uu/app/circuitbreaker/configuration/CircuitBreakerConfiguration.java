package uu.app.circuitbreaker.configuration;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBooleanProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.ComponentScan;
import uu.app.circuitbreaker.properties.CircuitBreakerProperties;

@AutoConfiguration
@ConditionalOnBooleanProperty("circuit-breaker.enabled")
@ComponentScan(basePackages = "uu.app.circuitbreaker")
@EnableConfigurationProperties({CircuitBreakerProperties.class})
public class CircuitBreakerConfiguration {

}
