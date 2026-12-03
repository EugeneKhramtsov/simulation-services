package uu.app.processingservice.client;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import uu.app.loadbalancer.loadbalancer.RegistryLoadBalancer;
import uu.app.loadbalancer.properties.LoadBalancerProperties;
import uu.app.processingservice.dto.DataDto;
import uu.app.processingservice.properties.ConnectionProperties;
import uu.app.registryclient.dto.InstanceInfo;

@Slf4j
@Component
@Profile("dynamic")
@RequiredArgsConstructor
public class DynamicRepositoryServiceClient implements RepositoryServiceClient {

    private final ConnectionProperties properties;
    private final RepositoryServiceClientHelper clientHelper;
    private final RegistryLoadBalancer loadBalancer;
    private final LoadBalancerProperties loadBalancerProperties;

    @Override
    public DataDto getData(Long id) {
        Exception exception = null;
        for (int i = 0; i <= loadBalancerProperties.getRetryCount(); i++) {
            InstanceInfo instanceInfo = loadBalancer.getInstance(properties.getName());
            try {
                return clientHelper.getData(instanceInfo.getIpAddress(), instanceInfo.getPort(), id);
            } catch (Exception e) {
                exception = e;
                log.error("Failed to get data, attempt #{}", i, e);
            }
        }

        throw new RuntimeException(exception);
    }

    @Override
    public DataDto saveData(DataDto dto) {
        Exception exception = null;
        for (int i = 0; i <= loadBalancerProperties.getRetryCount(); i++) {
            InstanceInfo instanceInfo = loadBalancer.getInstance(properties.getName());
            try {
                return clientHelper.saveData(instanceInfo.getIpAddress(), instanceInfo.getPort(), dto);
            } catch (Exception e) {
                exception = e;
                log.error("Failed to save data, attempt #{}", i, e);
            }
        }

        throw new RuntimeException(exception);
    }

    @Override
    public DataDto updateData(Long id, DataDto dto) {
        Exception exception = null;
        for (int i = 0; i <= loadBalancerProperties.getRetryCount(); i++) {
            InstanceInfo instanceInfo = loadBalancer.getInstance(properties.getName());
            try {
                return clientHelper.updateData(instanceInfo.getIpAddress(), instanceInfo.getPort(), id, dto);
            } catch (Exception e) {
                exception = e;
                log.error("Failed to update data, attempt #{}", i, e);
            }
        }

        throw new RuntimeException(exception);
    }

    @Override
    public void deleteData(Long id) {
        Exception exception = null;
        for (int i = 0; i <= loadBalancerProperties.getRetryCount(); i++) {
            InstanceInfo instanceInfo = loadBalancer.getInstance(properties.getName());
            try {
                clientHelper.deleteData(instanceInfo.getIpAddress(), instanceInfo.getPort(), id);
                return;
            } catch (Exception e) {
                exception = e;
                log.error("Failed to delete data, attempt #{}", i, e);
            }
        }
        throw new RuntimeException(exception);
    }
}
