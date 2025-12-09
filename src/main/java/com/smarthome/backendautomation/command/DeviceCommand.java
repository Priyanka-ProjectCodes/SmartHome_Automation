package com.smarthome.backendautomation.command;

import com.smarthome.backendautomation.device.Device;
import com.smarthome.backendautomation.enumTypes.ExecutionStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "device_command",
        indexes = @Index(name = "idx_command_correlation", columnList = "correlation_id"))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DeviceCommand {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // association to Device entity (assume Device is another JPA entity)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "device_id", nullable = false)
    private Device device;

    @Column(name = "command_type", nullable = false)
    private String commandType;   // ON, OFF, SET_BRIGHTNESS, SET_TEMP, LOCK, etc

    @Lob
    @Column(name = "payload_json", columnDefinition = "TEXT")
    private String payloadJson;   // JSON for values { "brightness": 80 }

    @Column(name = "issued_by")
    private String issuedBy;      // USER / SYSTEM

    @Column(name = "issued_at")
    private LocalDateTime issuedAt;

    @Column(name = "executed")
    private Boolean executed = false;

    @Column(name = "executed_at")
    private LocalDateTime executedAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "execution_status", nullable = false)
    private ExecutionStatus executionStatus;

    // SUCCESS / FAILED / TIMEOUT

    @Column(name = "failure_reason", columnDefinition = "TEXT")
    private String failureReason;     // Error details if failed

    private LocalDateTime createdAt;

    // To correlate MQTT command-response
    @Column(name = "correlation_id", nullable = false, unique = true)
    private String correlationId;     // UUID for device response mapping

    @PrePersist
    public void prePersist() {
        if (correlationId == null) {
            correlationId = UUID.randomUUID().toString();
        }
        if (issuedAt == null) {
            issuedAt = LocalDateTime.now();
        }
        if (createdAt == null) createdAt = LocalDateTime.now();
    }
}
