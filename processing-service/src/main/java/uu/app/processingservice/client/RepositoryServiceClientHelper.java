package uu.app.processingservice.client;

import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import uu.app.circuitbreaker.exceptions.CallNotPermittedException;
import uu.app.circuitbreaker.executors.CircuitBreakerExecutor;
import uu.app.circuitbreaker.properties.CircuitBreakerProperties;
import uu.app.processingservice.dto.DataDto;

import java.util.function.Supplier;

@Component
@RequiredArgsConstructor
public class RepositoryServiceClientHelper {

    public static final String SCHEME = "http";
    public static final String SIMULATION_DATA = "/simulation/data";
    private final RestClient restClient;
    private final CircuitBreakerExecutor circuitBreakerExecutor;
    private final CircuitBreakerProperties circuitBreakerProperties;

    public DataDto getData(String host, int port, Long id) throws CallNotPermittedException {
        Supplier<DataDto> restCall = () -> restClient.get()
                .uri(uriBuilder -> uriBuilder.scheme(SCHEME)
                        .host(host)
                        .port(port)
                        .path(SIMULATION_DATA)
                        .queryParam("id", id)
                        .build())
                .retrieve()
                .body(DataDto.class);

        return Boolean.TRUE.equals(circuitBreakerProperties.getEnabled())
                ? circuitBreakerExecutor.execute(host + ":" + port, restCall)
                : restCall.get();
    }

    public DataDto saveData(String host, int port, DataDto dto) throws CallNotPermittedException {
        Supplier<DataDto> restCall = () -> restClient.post()
                .uri(uriBuilder -> uriBuilder.scheme(SCHEME)
                        .host(host)
                        .port(port)
                        .path(SIMULATION_DATA)
                        .build())
                .contentType(MediaType.APPLICATION_JSON)
                .body(dto)
                .retrieve()
                .body(DataDto.class);

        return Boolean.TRUE.equals(circuitBreakerProperties.getEnabled())
                ? circuitBreakerExecutor.execute(host + ":" + port, restCall)
                : restCall.get();
    }

    public DataDto updateData(String host, int port, Long id, DataDto dto) throws CallNotPermittedException {
        Supplier<DataDto> restCall = () -> restClient.put()
                .uri(uriBuilder -> uriBuilder.scheme(SCHEME)
                        .host(host)
                        .port(port)
                        .path(SIMULATION_DATA)
                        .queryParam("id", id)
                        .build())
                .contentType(MediaType.APPLICATION_JSON)
                .body(dto)
                .retrieve()
                .body(DataDto.class);

        return Boolean.TRUE.equals(circuitBreakerProperties.getEnabled())
                ? circuitBreakerExecutor.execute(host + ":" + port, restCall)
                : restCall.get();
    }

    public void deleteData(String host, int port, Long id) throws CallNotPermittedException {
        Supplier<?> restCall = () -> restClient.delete()
                .uri(uriBuilder -> uriBuilder.scheme(SCHEME)
                        .host(host)
                        .port(port)
                        .path(SIMULATION_DATA)
                        .queryParam("id", id)
                        .build())
                .retrieve()
                .toBodilessEntity();

        if (Boolean.TRUE.equals(circuitBreakerProperties.getEnabled()))
            circuitBreakerExecutor.execute(host + ":" + port, restCall);
        else
            restCall.get();
    }
}
