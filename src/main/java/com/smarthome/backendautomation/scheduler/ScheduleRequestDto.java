package com.smarthome.backendautomation.scheduler;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.Map;

@Data
public class ScheduleRequestDto {

    private Long deviceId;

    private String commandType;      // "ON", "OFF", etc.

    private Map<String, Object> payload;  // { brightness: 70 } optional

    private LocalDateTime scheduledTime;  // 2025-11-29T19:00:00
}
