package com.smarthome.backendautomation.scheduler;

import com.smarthome.backendautomation.command.CommandRequestDto;
import com.smarthome.backendautomation.command.CommandService;
import com.smarthome.backendautomation.enumTypes.ScheduleStatus;
import lombok.AllArgsConstructor;
import org.quartz.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.util.HashMap;
import java.util.Map;

@Component
@PersistJobDataAfterExecution
@DisallowConcurrentExecution
@AllArgsConstructor
public class SchedulerExecutorJob implements Job {

    private final ObjectMapper objectMapper;
    @Autowired
    private CommandService commandService;

    @Autowired
    private ScheduleRepository scheduleRepo;

    @Override
    public void execute(JobExecutionContext context) throws JobExecutionException {

        JobDataMap data = context.getMergedJobDataMap();

        Long scheduleId = data.getLong("scheduleId");
        Long deviceId = data.getLong("deviceId");
        String commandType = data.getString("commandType");
        String payloadJson = data.getString("payloadJson");

        // Fetch schedule
        DeviceSchedule schedule = scheduleRepo.findById(scheduleId)
                .orElseThrow(() -> new JobExecutionException("Schedule not found"));

        if (schedule.getStatus() != ScheduleStatus.ACTIVE) {
            return; // Skip cancelled or completed schedules
        }

        // Execute command
        try {
            CommandRequestDto dto = new CommandRequestDto();
            dto.setDeviceId(deviceId);
            dto.setCommandType(commandType);

            Map<String, Object> payloadMap = new HashMap<>();
            if (payloadJson != null && !payloadJson.isBlank()) {
                payloadMap = objectMapper.readValue(payloadJson, new TypeReference<>() {});
            }
            dto.setPayload(payloadMap);

            dto.setIssuedBy("SYSTEM");
            commandService.sendCommand(dto);

            // Update schedule status
            schedule.setStatus(ScheduleStatus.COMPLETED);
            scheduleRepo.save(schedule);

        } catch (Exception ex) {
            throw new JobExecutionException("Failed executing scheduled command", ex);
        }
    }
}
