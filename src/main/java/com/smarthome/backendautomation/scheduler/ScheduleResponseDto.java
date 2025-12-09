package com.smarthome.backendautomation.scheduler;

import com.smarthome.backendautomation.enumTypes.ScheduleStatus;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Map;

@Data
public class ScheduleResponseDto {

    private Long id;
    private Long deviceId;

    private String commandType;
    private Map<String, Object> payload;

    private LocalDateTime scheduledTime;
    private ScheduleStatus status;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
