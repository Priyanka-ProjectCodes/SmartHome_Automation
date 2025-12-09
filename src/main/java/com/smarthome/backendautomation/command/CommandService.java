package com.smarthome.backendautomation.command;


import com.smarthome.backendautomation.device.Device;
import com.smarthome.backendautomation.device.DeviceRepository;
import com.smarthome.backendautomation.enumTypes.ExecutionStatus;
import com.smarthome.backendautomation.mqtt.CommandPublisher;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@Service
@AllArgsConstructor
public class CommandService {

    private final DeviceRepository deviceRepo;
    private final CommandRepository commandRepo;
    private final CommandMapper mapper;
    private final CommandPublisher publisher;
    private final TaskScheduler taskScheduler;
    private final ObjectMapper objectMapper;
    /**
     * SEND COMMAND → Called by Controller
     */
    @Transactional
    public CommandResponseDto sendCommand(CommandRequestDto dto) {

        System.out.println("from command controller");
        Device device = deviceRepo.findById(dto.getDeviceId())
                .orElseThrow(() -> new RuntimeException("Device not found"));

        // Create command entity
        DeviceCommand command = mapper.toEntity(dto, device);
        command.setExecutionStatus(ExecutionStatus.PENDING);   // important
        command.setExecuted(false);              // important
        commandRepo.save(command);

        try {
            publisher.publishCommand(command);
        } catch (Exception e) {
            handlePublishFailure(command, e);
            throw new RuntimeException("Failed to publish command", e);
        }
        scheduleCommandTimeout(command.getCorrelationId());
        return mapper.toDto(command);
    }

    /**
     * Called by MQTT → when device responds
     */
    @Transactional
    public void updateCommandExecution(String correlationId, Boolean success, String reason) {

        DeviceCommand cmd = commandRepo.findByCorrelationId(correlationId)
                .orElseThrow(() -> new RuntimeException("Command not found for: " + correlationId));

        // Prevent duplicate processing
        if (Boolean.TRUE.equals(cmd.getExecuted())) {
            return;
        }

        cmd.setExecuted(true);
        cmd.setExecutedAt(LocalDateTime.now());

        if (Boolean.TRUE.equals(success)) {
            cmd.setExecutionStatus(ExecutionStatus.SUCCESS);
            cmd.setFailureReason(null);
        } else {
            cmd.setExecutionStatus(ExecutionStatus.FAILED);
            cmd.setFailureReason(reason != null ? reason : "Device reported failure");
        }

        commandRepo.save(cmd);
    }

    /**
     * Timeout handler → if device does NOT respond
     */
    @Transactional
    public void markCommandTimeout(String correlationId) {

        commandRepo.findByCorrelationId(correlationId).ifPresent(cmd -> {

            if (Boolean.TRUE.equals(cmd.getExecuted())) return;

            cmd.setExecuted(true);
            cmd.setExecutionStatus(ExecutionStatus.TIMEOUT);
            cmd.setExecutedAt(LocalDateTime.now());
            cmd.setFailureReason("Device did not respond in allocated time");

            commandRepo.save(cmd);
        });
    }

    /**
     * Handles MQTT publish failures cleanly
     */
    private void handlePublishFailure(DeviceCommand command, Exception e) {

        command.setExecutionStatus(ExecutionStatus.FAILED);
        command.setFailureReason("Publish failed: " + e.getMessage());
        command.setExecuted(true);
        command.setExecutedAt(LocalDateTime.now());

        commandRepo.save(command);
    }

    public Optional<CommandResponseDto> getCommandById(Long id) {
        return commandRepo.findById(id)
                .map(mapper::toDto);
    }

    public List<CommandResponseDto> getCommandsForDevice(Long deviceId) {
        return commandRepo.findByDeviceIdOrderByCreatedAtDesc(deviceId)
                .stream()
                .map(mapper::toDto)
                .toList();
    }

    private void scheduleCommandTimeout(String correlationId) {
        LocalDateTime time = LocalDateTime.now().plusSeconds(7);
        taskScheduler.schedule(
                () -> markCommandTimeout(correlationId),
                Date.from(time.atZone(ZoneId.systemDefault()).toInstant())
        );
    }
    //Option B (best):
    //
    //Use Spring @Scheduled job to check stale commands every 10 sec.


}

