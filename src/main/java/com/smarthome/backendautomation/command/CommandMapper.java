package com.smarthome.backendautomation.command;

import com.smarthome.backendautomation.device.Device;
import com.smarthome.backendautomation.enumTypes.ExecutionStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class CommandMapper {
    private final ObjectMapper mapper; // injected by Spring (better than new ObjectMapper())

    public DeviceCommand toEntity(CommandRequestDto dto, Device device) {
        DeviceCommand cmd = new DeviceCommand();
        cmd.setDevice(device);
        cmd.setCommandType(dto.getCommandType());
        try {
            cmd.setPayloadJson(dto.getPayload() != null ? mapper.writeValueAsString(dto.getPayload()) : "{}");
        } catch (Exception e) {
            throw new RuntimeException("Failed to serialize payload", e);
        }
        cmd.setIssuedBy(dto.getIssuedBy() == null ? "USER" : dto.getIssuedBy());
       // cmd.setIssuedBy(dto.getIssuedBy());
//        cmd.setIssuedAt(LocalDateTime.now());
//        cmd.setCorrelationId(UUID.randomUUID().toString());
        cmd.setExecuted(false);
        cmd.setExecutionStatus(ExecutionStatus.PENDING);
        return cmd;
    }

    public CommandResponseDto toDto(DeviceCommand cmd) {
        Map<String, Object> payload = new LinkedHashMap<>();

        try {
            if (cmd.getPayloadJson() != null) {
                payload = mapper.readValue(cmd.getPayloadJson(), new TypeReference<Map<String, Object>>() {});
            }
        } catch (Exception ignored) {}

        return CommandResponseDto.builder()
                .commandId(cmd.getId())
                .deviceId(cmd.getDevice() != null ? cmd.getDevice().getId() : null)
                .commandType(cmd.getCommandType())
                .payload(payload)
                .executed(cmd.getExecuted())
                .executedAt(cmd.getExecutedAt())
                .executionStatus(cmd.getExecutionStatus())
                .failureReason(cmd.getFailureReason())
                .correlationId(cmd.getCorrelationId())
                .build();
    }
}
