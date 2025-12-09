package com.smarthome.backendautomation.device;



import com.smarthome.backendautomation.deviceStatus.DeviceStatusService;
import com.smarthome.backendautomation.enumTypes.EventType;
import com.smarthome.backendautomation.enumTypes.TriggerType;
import com.smarthome.backendautomation.eventlog.DeviceEventLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DeviceService {

    private final DeviceRepository deviceRepository;
    private final DeviceMapper deviceMapper;
    private final DeviceStatusService statusService;
    private final DeviceEventLogService eventLogService;

    /**
     * Create a new device.
     */
    public DeviceDto createDevice(DeviceCreateRequestDto dto) {
        Device device = deviceMapper.fromCreateDto(dto);

        device.setOnline(false);
        device.setLastSeen(null);

        deviceRepository.save(device);

        // Create empty device status
        statusService.initializeStatus(device);

        // Log event
        eventLogService.log(device, EventType.DEVICE_CREATED, TriggerType.USER, null, null);

        return deviceMapper.toDto(device);
    }

    /**
     * Fetch a device by ID.
     */
    public DeviceDto getDevice(Long id) {
        Device device = deviceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Device not found"));
        return deviceMapper.toDto(device);
    }

    /**
     * List all devices.
     */
    public List<DeviceDto> getAllDevices() {
        System.out.println("Device Service..");
        return deviceRepository.findAll()
                .stream()
                .map(deviceMapper::toDto)
                .collect(Collectors.toList());
    }

    /**
     * Mark device alive.
     */
    public void updateHeartbeat(Long deviceId) {
        Device device = deviceRepository.findById(deviceId)
                .orElseThrow(() -> new RuntimeException("Device not found"));

        device.setOnline(true);
        device.setLastSeen(LocalDateTime.now());
        deviceRepository.save(device);
    }

    /**
     * Mark device offline manually (rare).
     */
    public void markOffline(Long id) {
        Device device = deviceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Device not found"));

        device.setOnline(false);
        deviceRepository.save(device);
    }

    /**
     * Update device info (name/type).
     */
    public DeviceDto updateDevice(Long id, DeviceCreateRequestDto dto) {
        Device device = deviceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Device not found"));

        device.setName(dto.getName());
        device.setType(deviceMapper.fromCreateDto(dto).getType());

        deviceRepository.save(device);

        return deviceMapper.toDto(device);
    }

    /**
     * Delete a device fully.
     */
    public void deleteDevice(Long id) {
        if (!deviceRepository.existsById(id)) {
            throw new RuntimeException("Device not found");
        }
        deviceRepository.deleteById(id);
    }
}
