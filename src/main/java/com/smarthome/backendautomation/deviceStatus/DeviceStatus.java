package com.smarthome.backendautomation.deviceStatus;

import com.smarthome.backendautomation.device.Device;
import jakarta.persistence.*;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "device_status")
public class DeviceStatus {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Stored as JSON string in DB
    @Column(columnDefinition = "TEXT")
    private String stateJson;

    private String updatedBy;     // USER / SYSTEM / DEVICE
    private String statusType;    // ACTUATOR / SENSOR

    private LocalDateTime updatedAt;

    @OneToOne
    @JoinColumn(name = "device_id")
    private Device device;

    // --- IMPORTANT: helper method ---
    public void updateState(String jsonState, String updatedBy) {
        this.stateJson = jsonState;
        this.updatedBy = updatedBy;
        this.updatedAt = LocalDateTime.now();
    }

    // getters & setters
}
