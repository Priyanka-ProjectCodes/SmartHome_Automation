package com.smarthome.backendautomation.automation;

public class AutomationRuleMapper {

    public static AutomationRuleDto toDto(AutomationRule rule) {
        AutomationRuleDto dto = new AutomationRuleDto();
        dto.setId(rule.getId());
        dto.setTriggerDeviceId(rule.getTriggerDeviceId());
        dto.setTriggerEvent(rule.getTriggerEvent());
        dto.setConditionValue(rule.getConditionValue());
        dto.setTargetDeviceId(rule.getTargetDeviceId());
        dto.setActionType(rule.getActionType());
        dto.setActionPayloadJson(rule.getActionPayloadJson());
        dto.setEnabled(rule.isEnabled());
        return dto;
    }

    public static AutomationRule toEntity(AutomationRuleDto dto) {
        return AutomationRule.builder()
                .id(dto.getId())
                .triggerDeviceId(dto.getTriggerDeviceId())
                .triggerEvent(dto.getTriggerEvent())
                .conditionValue(dto.getConditionValue())
                .targetDeviceId(dto.getTargetDeviceId())
                .actionType(dto.getActionType())
                .actionPayloadJson(dto.getActionPayloadJson())
                .enabled(dto.isEnabled())
                .build();
    }
}
