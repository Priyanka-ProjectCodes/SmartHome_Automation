package com.smarthome.backendautomation.scheduler;

import com.smarthome.backendautomation.enumTypes.ScheduleStatus;
import org.springframework.stereotype.Component;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.util.Map;

@Component
public class SchedulerCommandMapper {

    private final ObjectMapper objectMapper = new ObjectMapper();

    public DeviceSchedule toEntity(ScheduleRequestDto dto) {
        DeviceSchedule entity = new DeviceSchedule();

        entity.setDeviceId(dto.getDeviceId());
        entity.setCommandType(dto.getCommandType());
        entity.setScheduledTime(dto.getScheduledTime());

        entity.setPayloadJson(toJson(dto.getPayload()));

        entity.setStatus(ScheduleStatus.ACTIVE);

        return entity;
    }

    public ScheduleResponseDto toDto(DeviceSchedule entity) {
        ScheduleResponseDto dto = new ScheduleResponseDto();

        dto.setId(entity.getId());
        dto.setDeviceId(entity.getDeviceId());
        dto.setCommandType(entity.getCommandType());

        dto.setPayload(toMap(entity.getPayloadJson()));

        dto.setScheduledTime(entity.getScheduledTime());
        dto.setStatus(entity.getStatus());

        dto.setCreatedAt(entity.getCreatedAt());
        dto.setUpdatedAt(entity.getUpdatedAt());

        return dto;
    }

    public String toJson(Map<String, Object> map) {
        try {
            return map == null ? null : objectMapper.writeValueAsString(map);
        } catch (Exception e) {
            throw new RuntimeException("Error converting schedule payload to JSON");
        }
    }

    public Map<String, Object> toMap(String json) {
        if (json == null) return null;
        try {
            return objectMapper.readValue(
                    json, new TypeReference<Map<String, Object>>() {});
        } catch (Exception e) {
            return null;
        }
    }
}
