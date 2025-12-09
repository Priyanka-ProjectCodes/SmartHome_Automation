package com.smarthome.backendautomation.automation;

import com.smarthome.backendautomation.command.CommandService;
import com.smarthome.backendautomation.deviceStatus.DeviceStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class AutomationEngine {

    private final AutomationRuleRepository ruleRepo;
    private final CommandService commandService;

    /**
     * Called whenever a device sends a new status update.
     */
    public void evaluate(DeviceStatus updatedStatus) {

        Long deviceId = updatedStatus.getDevice().getId();

        List<AutomationRule> rules =
                ruleRepo.findByTriggerDeviceIdAndEnabled(deviceId, true);

        if (rules.isEmpty()) return;

        for (AutomationRule rule : rules) {
            if (matchCondition(rule, updatedStatus)) {
                executeAction(rule);
            }
        }
    }

    /**
     * Check whether the rule condition matches the updated device status.
     */
    private boolean matchCondition(AutomationRule rule, DeviceStatus status) {

        switch (rule.getTriggerEvent()) {

            case MOTION_DETECTED:
                return status.isMotionDetected();    // boolean getter

            case MOTION_CLEARED:
                return !status.isMotionDetected();

            case TEMP_ABOVE:
                try {
                    double threshold = Double.parseDouble(rule.getConditionValue());
                    return status.getTemperature() > threshold;
                } catch (Exception e) {
                    return false;
                }

            case TEMP_BELOW:
                try {
                    double threshold = Double.parseDouble(rule.getConditionValue());
                    return status.getTemperature() < threshold;
                } catch (Exception e) {
                    return false;
                }

            case DEVICE_ONLINE:
                return status.isOnline();

            case DEVICE_OFFLINE:
                return !status.isOnline();

            default:
                return false;
        }
    }

    /**
     * Execute the rule action → send command to target device.
     */
    private void executeAction(AutomationRule rule) {

        log.info("Automation triggered: Rule {}", rule.getId());

        commandService.sendCommand(
                rule.getTargetDeviceId(),
                rule.getActionType().name(),
                rule.getActionPayloadJson()
        );
    }
}
