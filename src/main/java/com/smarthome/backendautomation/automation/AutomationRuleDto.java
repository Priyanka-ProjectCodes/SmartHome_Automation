package com.smarthome.backendautomation.automation;

import com.smarthome.backendautomation.enumTypes.*;
import lombok.Data;

@Data
public class AutomationRuleDto {

    private Long id;

    private Long triggerDeviceId;
    private TriggerEvent triggerEvent;
    private String conditionValue;

    private Long targetDeviceId;
    private ActionType actionType;
    private String actionPayloadJson;

    private boolean enabled;
}
