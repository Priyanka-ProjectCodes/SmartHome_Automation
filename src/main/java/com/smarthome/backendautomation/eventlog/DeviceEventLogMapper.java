package com.smarthome.backendautomation.eventlog;

import org.springframework.stereotype.Component;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.util.Map;

@Component
public class DeviceEventLogMapper {

    private final ObjectMapper objectMapper = new ObjectMapper();

    public DeviceEventLogDto toDto(DeviceEventLog log) {
        DeviceEventLogDto dto = new DeviceEventLogDto();
        dto.setId(log.getId());
        dto.setDeviceId(log.getDevice().getId());
        dto.setEventType(log.getEventType());
        dto.setTriggeredBy(log.getTriggeredBy());
        dto.setCreatedAt(log.getCreatedAt());

        dto.setOldState(toMap(log.getOldStateJson()));
        dto.setNewState(toMap(log.getNewStateJson()));

        return dto;
    }

    public String toJson(Map<String, Object> map) {
        if (map == null) return null;
        try {
            return objectMapper.writeValueAsString(map);
        } catch (Exception e) {
            throw new RuntimeException("Error writing event log JSON");
        }
    }

    public Map<String, Object> toMap(String json) {
        if (json == null) return null;
        try {
            return objectMapper.readValue(json, new TypeReference<Map<String, Object>>() {});
        } catch (Exception e) {
            return null; // invalid JSON → return null
        }
    }
}
