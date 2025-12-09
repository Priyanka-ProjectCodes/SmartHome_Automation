package com.smarthome.backendautomation.eventlog;

import com.smarthome.backendautomation.device.Device;
import com.smarthome.backendautomation.enumTypes.EventType;
import com.smarthome.backendautomation.enumTypes.TriggerType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class DeviceEventLogService {

    private final DeviceEventLogRepository repo;
    private final DeviceEventLogMapper mapper;


    // Generic log method
    public void log(Device device,
                    EventType eventType,
                    TriggerType triggeredBy,
                    Map<String, Object> oldState,
                    Map<String, Object> newState) {

        if (device == null)
            throw new IllegalArgumentException("Device cannot be null during event logging");

        DeviceEventLog log = new DeviceEventLog();
        log.setDevice(device);
        log.setEventType(eventType);
        log.setTriggeredBy(triggeredBy);

        log.setOldStateJson(mapper.toJson(oldState));
        log.setNewStateJson(mapper.toJson(newState));

        repo.save(log);
    }

    // Specific log helpers
    public void logStatusUpdate(Device device,
                                Map<String, Object> oldState,
                                Map<String, Object> newState,
                                String updatedBy) {
        TriggerType trigger = safeTrigger(updatedBy);
        log(device,
                EventType.STATUS_UPDATED,
                trigger,
                oldState,
                newState);
    }

    public void logDeviceCreated(Device device) {
        log(device,
                EventType.DEVICE_CREATED,
                TriggerType.SYSTEM,
                null,
                null);
    }
    private TriggerType safeTrigger(String updatedBy) {
        if (updatedBy == null) return TriggerType.SYSTEM;

        try {
            return TriggerType.valueOf(updatedBy.toUpperCase());
        } catch (Exception e) {
            return TriggerType.SYSTEM;   // fallback
        }
    }
}
