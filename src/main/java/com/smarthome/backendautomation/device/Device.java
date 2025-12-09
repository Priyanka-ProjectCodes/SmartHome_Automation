package com.smarthome.backendautomation.device;

import com.smarthome.backendautomation.deviceStatus.DeviceStatus;
import com.smarthome.backendautomation.enumTypes.*;
import com.smarthome.backendautomation.eventlog.DeviceEventLog;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "devices")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Device {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Enumerated(EnumType.STRING)
    private DeviceType type;  // LIGHT, FAN, OUTLET, SENSOR, etc.

    private Boolean online;   // True = device alive

    private LocalDateTime lastSeen;

    // One device has one status (JSON state)
    @OneToOne(mappedBy = "device", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private DeviceStatus status;

    // timestamps
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @PrePersist
    public void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = createdAt;
        online = false;
    }

    @PreUpdate
    public void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    // Event logs linked to device
    @OneToMany(mappedBy = "device", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DeviceEventLog> eventLogs = new ArrayList<>();

//    // Schedules linked to this device
//    @OneToMany(mappedBy = "device", cascade = CascadeType.ALL, orphanRemoval = true)
//    private List<Schedule> schedules = new ArrayList<>();
}
