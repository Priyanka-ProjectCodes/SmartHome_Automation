package com.smarthome.backendautomation.scheduler;

import com.smarthome.backendautomation.enumTypes.ScheduleStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ScheduleRepository extends JpaRepository<DeviceSchedule, Long> {

    List<DeviceSchedule> findByStatus(ScheduleStatus status);

    List<DeviceSchedule> findByDeviceId(Long deviceId);

    List<DeviceSchedule> findByScheduledTimeBefore(LocalDateTime time);
}
