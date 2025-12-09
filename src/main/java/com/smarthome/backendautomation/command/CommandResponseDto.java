package com.smarthome.backendautomation.command;

import com.smarthome.backendautomation.enumTypes.ExecutionStatus;
import lombok.*;
import java.time.LocalDateTime;
import java.util.Map;
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CommandResponseDto {
    private Long commandId;//id
    private Long deviceId;
    private String commandType;
    private Map<String, Object> payload;//payloadJson
    private Boolean executed;
    private LocalDateTime executedAt;
    private ExecutionStatus executionStatus;
    private String failureReason;
    private String correlationId;
    private LocalDateTime createdAt;
}