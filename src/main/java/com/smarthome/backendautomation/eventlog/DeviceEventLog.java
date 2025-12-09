package com.smarthome.backendautomation.eventlog;

import com.smarthome.backendautomation.device.Device;
import com.smarthome.backendautomation.enumTypes.EventType;
import com.smarthome.backendautomation.enumTypes.TriggerType;
import jakarta.persistence.*;
import lombok.Data;


import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "device_event_logs")
public class DeviceEventLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "device_id")
    private Device device;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EventType eventType;      // STATUS_UPDATED, DEVICE_CREATED, COMMAND_SENT...

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TriggerType triggeredBy;  // USER, SYSTEM, DEVICE, SCHEDULE

    @Column(columnDefinition = "json")
    private String oldStateJson;

    @Column(columnDefinition = "json")
    private String newStateJson;

    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
        createdAt = LocalDateTime.now();
    }
}
