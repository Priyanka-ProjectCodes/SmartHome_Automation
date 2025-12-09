package com.smarthome.backendautomation.scheduler;

import com.smarthome.backendautomation.enumTypes.ScheduleStatus;
import lombok.RequiredArgsConstructor;
import org.quartz.*;
import org.springframework.stereotype.Service;

import java.time.ZoneId;
import java.util.Date;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ScheduleService {

    private final org.quartz.Scheduler scheduler;  // Quartz Scheduler
    private final ScheduleRepository scheduleRepo;
    private final SchedulerCommandMapper mapper;

    public ScheduleResponseDto createSchedule(ScheduleRequestDto dto) {

        DeviceSchedule schedule = mapper.toEntity(dto);
        schedule = scheduleRepo.save(schedule);

        registerQuartzJob(schedule);

        return mapper.toDto(schedule);
    }

    public void cancelSchedule(Long id) {
        DeviceSchedule schedule = scheduleRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Schedule not found"));

        schedule.setStatus(ScheduleStatus.CANCELLED);
        scheduleRepo.save(schedule);

        deleteQuartzJob(id);
    }

    public List<ScheduleResponseDto> listAll() {
        return scheduleRepo.findAll()
                .stream()
                .map(mapper::toDto)
                .toList();
    }

    // -------------------------
    // REGISTER JOB IN QUARTZ
    // -------------------------
    private void registerQuartzJob(DeviceSchedule schedule) {

        try {

            JobDetail jobDetail = JobBuilder.newJob(SchedulerExecutorJob.class)
                    .withIdentity("schedule-job-" + schedule.getId(), "schedules")
                    .usingJobData("scheduleId", schedule.getId())
                    .usingJobData("deviceId", schedule.getDeviceId())
                    .usingJobData("commandType", schedule.getCommandType())
                    .usingJobData("payloadJson", schedule.getPayloadJson())
                    .build();

            Trigger trigger = TriggerBuilder.newTrigger()
                    .withIdentity("schedule-trigger-" + schedule.getId(), "schedules")
                    .startAt(Date.from(schedule.getScheduledTime()
                            .atZone(ZoneId.systemDefault()).toInstant()))
                    .withSchedule(SimpleScheduleBuilder.simpleSchedule()
                            .withMisfireHandlingInstructionFireNow())
                    .build();

            scheduler.scheduleJob(jobDetail, trigger);

        } catch (SchedulerException e) {
            throw new RuntimeException("Failed to schedule job", e);
        }
    }


    // -------------------------
    // DELETE JOB FROM QUARTZ
    // -------------------------
    private void deleteQuartzJob(Long scheduleId) {
        try {
            JobKey key = new JobKey("schedule-job-" + scheduleId, "schedules");
            scheduler.deleteJob(key);
        } catch (SchedulerException e) {
            throw new RuntimeException("Failed to delete job", e);
        }
    }
}
