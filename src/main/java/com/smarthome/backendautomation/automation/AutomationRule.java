package com.smarthome.backendautomation.automation;


import com.smarthome.backendautomation.enumTypes.ActionType;
import com.smarthome.backendautomation.enumTypes.TriggerEvent;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "automation_rules")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AutomationRule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Trigger
    private Long triggerDeviceId;

    @Enumerated(EnumType.STRING)
    private TriggerEvent triggerEvent;   // MOTION_DETECTED, TEMP_ABOVE, etc.

    // Condition value if needed (optional)
    private String conditionValue;       // e.g., temperature > 30

    // Action
    private Long targetDeviceId;

    @Enumerated(EnumType.STRING)
    private ActionType actionType;       // TURN_ON, TURN_OFF, SET_TEMP

    @Column(columnDefinition = "json")
    private String actionPayloadJson;    // {"brightness":80}

    private boolean enabled = true;
}
