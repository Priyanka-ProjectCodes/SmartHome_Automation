package com.smarthome.backendautomation.command;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CommandRepository extends JpaRepository<DeviceCommand, Long> {
    Optional<DeviceCommand> findByCorrelationId(String correlationId);

    Optional<DeviceCommand> findByDeviceIdOrderByCreatedAtDesc(Long deviceId);
}