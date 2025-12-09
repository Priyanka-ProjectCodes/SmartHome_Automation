package com.smarthome.backendautomation.scheduler;

import com.smarthome.backendautomation.enumTypes.ScheduleStatus;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "scheduler_commands")
public class DeviceSchedule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long deviceId;
    private String commandType;        // ON / OFF / SET_TEMP / etc.

    @Column(columnDefinition = "json")
    private String payloadJson;        // { "brightness": 70 }

    private LocalDateTime scheduledTime;

    // ACTIVE, CANCELLED, COMPLETED
    @Enumerated(EnumType.STRING)
    private ScheduleStatus status;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @PrePersist
    public void prePersist() {
        createdAt = LocalDateTime.now();
        updatedAt = createdAt;
        if (status == null) status = ScheduleStatus.ACTIVE;
    }

    @PreUpdate
    public void preUpdate() {
        updatedAt = LocalDateTime.now();
    }


}
