package com.smarthome.backendautomation.device;

import com.smarthome.backendautomation.enumTypes.DeviceType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;


import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface DeviceRepository extends JpaRepository<Device, Long> {

    // Find all devices by type (LIGHT, FAN, SENSOR, etc.)
    List<Device> findByType(DeviceType type);

    // Find all ONLINE devices
    List<Device> findByOnlineTrue();

    // Find all OFFLINE devices
    List<Device> findByOnlineFalse();

    // Find devices that haven't sent heartbeat recently → for offline detection
    List<Device> findByLastSeenBefore(LocalDateTime time);

    // Check if a device name already exists
    boolean existsByName(String name);
}
