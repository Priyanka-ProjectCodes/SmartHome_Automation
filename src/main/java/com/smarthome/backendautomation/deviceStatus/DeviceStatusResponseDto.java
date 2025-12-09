package com.smarthome.backendautomation.deviceStatus;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Map;

@Data
@Builder
public class DeviceStatusResponseDto {

    private Long id;
    private Long deviceId;
    private Map<String, Object> state;
    private String updatedBy;
    private String statusType;
    private LocalDateTime updatedAt;
}
