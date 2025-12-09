package com.smarthome.backendautomation.deviceStatus;

import lombok.Data;

import java.util.Map;
@Data
public class DeviceStatusDto {

    private Long deviceId;
    private Map<String, Object> state;   // incoming JSON
    private String updatedBy;            // USER / SYSTEM / DEVICE
    private String statusType;           // ACTUATOR / SENSOR
}
