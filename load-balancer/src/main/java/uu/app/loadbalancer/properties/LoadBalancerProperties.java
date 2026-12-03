package uu.app.loadbalancer.properties;

import lombok.Builder;
import lombok.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Value
@Builder
@ConfigurationProperties(prefix = "load-balancer")
public class LoadBalancerProperties {
    Integer retryCount;
}
