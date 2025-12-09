package com.smarthome.backendautomation.deviceStatus;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;


import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class DeviceStatusMapper {

    private final ObjectMapper objectMapper;

    // Convert Entity to Response DTO
    public DeviceStatusResponseDto toDto(DeviceStatus entity) {
        if (entity == null) return null;

        return DeviceStatusResponseDto.builder()
                .id(entity.getId())
                .deviceId(entity.getDevice().getId())
                .updatedBy(entity.getUpdatedBy())
                .statusType(entity.getStatusType())
                .updatedAt(entity.getUpdatedAt())
                .state(toMap(entity.getStateJson()))
                .build();
    }

    // Convert JSON String → Map
    public Map<String, Object> toMap(String json) {
        if (json == null || json.isBlank()) return new LinkedHashMap<>();
        try {
            return objectMapper.readValue(
                    json, new TypeReference<Map<String, Object>>() {});
        } catch (Exception e) {
            return new LinkedHashMap<>();
        }
    }

    // Convert Map → JSON String
    public String toJson(Map<String, Object> map) {
        try {
            return objectMapper.writeValueAsString(map);
        } catch (Exception e) {
            throw new RuntimeException("Error converting state to JSON");
        }
    }
}
