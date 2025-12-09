package com.smarthome.backendautomation.deviceStatus;


import com.smarthome.backendautomation.device.Device;
import com.smarthome.backendautomation.device.DeviceRepository;
import com.smarthome.backendautomation.eventlog.DeviceEventLogService;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
@AllArgsConstructor
public class DeviceStatusService {

    private final DeviceRepository deviceRepository;
    private final DeviceStatusRepository statusRepository;
    private final DeviceStatusMapper mapper;
    private final DeviceEventLogService eventLogService;

    @Transactional
    public DeviceStatusResponseDto updateStatus(DeviceStatusDto dto) {

        Device device = deviceRepository.findById(dto.getDeviceId())
                .orElseThrow(() -> new RuntimeException("Device not found"));

        // Device is alive when status arrives
        device.setOnline(true);
        device.setLastSeen(LocalDateTime.now());
       // deviceRepository.save(device);

        DeviceStatus status = device.getStatus();
        if (status == null) {
            status = initializeStatus(device);
        }

        // old state
        Map<String, Object> oldState = normalize(mapper.toMap(status.getStateJson()));
        Map<String, Object> newState = normalize(dto.getState());

        // deep copy for event log
        Map<String, Object> oldStateCopy = new HashMap<>(oldState);
        Map<String, Object> newStateCopy = new HashMap<>(newState);

        boolean stateChanged = !oldState.equals(newState);
        status.updateState(
                mapper.toJson(newState),
                dto.getUpdatedBy());

        statusRepository.save(status);

        // Create event log
        if (stateChanged) {
            eventLogService.logStatusUpdate(device,
                    oldStateCopy,
                    newStateCopy,
                    dto.getUpdatedBy());
        }

        return mapper.toDto(status);
    }

    @Transactional
    public DeviceStatus initializeStatus(Device device) {

        // If status already exists → skip
        if (device.getStatus() != null) {
            return device.getStatus();
        }

        DeviceStatus status = new DeviceStatus();
        status.setDevice(device);

        // default empty JSON
        status.setStateJson("{}");

        status.setStatusType(device.getType().isSensor() ? "SENSOR" : "ACTUATOR");
        status.setUpdatedBy("SYSTEM");
        status.setUpdatedAt(LocalDateTime.now());

        statusRepository.save(status);

        return status;
    }

    private Map<String, Object> normalize(Map<String, Object> map) {
        Map<String, Object> output = new HashMap<>();
        for (String k : map.keySet()) {
            Object v = map.get(k);
            if (v instanceof Double) {
                Double d = (Double) v;
                if (d == Math.floor(d))
                    v = d.intValue();
            }
            output.put(k, v);
        }
        return output;
    }


}
