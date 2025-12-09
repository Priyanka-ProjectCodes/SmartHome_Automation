package com.smarthome.backendautomation.eventlog;

import com.smarthome.backendautomation.enumTypes.*;
import lombok.Data;


import java.time.LocalDateTime;
import java.util.Map;
@Data
public class DeviceEventLogDto {

    private Long id;
    private Long deviceId;
    private EventType eventType;
    private TriggerType triggeredBy;

    private Map<String, Object> oldState;
    private Map<String, Object> newState;

    private LocalDateTime createdAt;
}
