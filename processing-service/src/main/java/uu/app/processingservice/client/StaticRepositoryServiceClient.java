package uu.app.processingservice.client;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import uu.app.circuitbreaker.exceptions.CallNotPermittedException;
import uu.app.processingservice.dto.DataDto;
import uu.app.processingservice.properties.ConnectionProperties;
import uu.app.processingservice.properties.ConnectionProperties.InstanceConnectionProperties;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

@Slf4j
@Component
@Profile("static")
@RequiredArgsConstructor
public class StaticRepositoryServiceClient implements RepositoryServiceClient {

    private final ConnectionProperties properties;
    private final RepositoryServiceClientHelper clientHelper;

    private final AtomicInteger roundRobinIndex = new AtomicInteger(0);

    @Override
    public DataDto getData(Long id) {
        InstanceConnectionProperties instance = getInstance();
        try {
            return clientHelper.getData(instance.getHost(), instance.getPort(), id);
        } catch (Exception e) {
            log.error("Failed to get data", e);
        }
        return null;
    }

    @Override
    public DataDto saveData(DataDto dto) {
        InstanceConnectionProperties instance = getInstance();
        try {
            return clientHelper.saveData(instance.getHost(), instance.getPort(), dto);
        } catch (Exception e) {
            log.error("Failed to save data", e);
        }
        return null;
    }

    @Override
    public DataDto updateData(Long id, DataDto dto) {
        InstanceConnectionProperties instance = getInstance();
        try {
            return clientHelper.updateData(instance.getHost(), instance.getPort(), id, dto);
        } catch (Exception e) {
            log.error("Failed to update data", e);
        }
        return null;
    }

    @Override
    public void deleteData(Long id) {
        InstanceConnectionProperties instance = getInstance();
        try {
            clientHelper.deleteData(instance.getHost(), instance.getPort(), id);
        } catch (Exception e) {
            log.error("Failed to delete data", e);
        }
    }

    private InstanceConnectionProperties getInstance() {
        List<InstanceConnectionProperties> instances = properties.getInstances();
        if (instances.size() <= roundRobinIndex.get()) {
            roundRobinIndex.set(0);
        }

        return instances.get(roundRobinIndex.getAndIncrement());
    }
}
