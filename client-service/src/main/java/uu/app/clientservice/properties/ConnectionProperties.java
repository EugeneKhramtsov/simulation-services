package uu.app.clientservice.properties;

import lombok.Builder;
import lombok.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

@Value
@Builder
@ConfigurationProperties(prefix = "service.connection.processing-service")
public class ConnectionProperties {

    String name;
    List<InstanceConnectionProperties> instances;

    @Value
    @Builder
    public static class InstanceConnectionProperties {
        String host;
        int port;
    }
}
