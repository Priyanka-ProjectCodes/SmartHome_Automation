package com.smarthome.backendautomation.enumTypes;

public enum DeviceType {
    LIGHT,
    FAN,
    SWITCH,
    MOTION_SENSOR,
    TEMP_SENSOR,
    DOOR_SENSOR,
    OUTLET,
    OTHER;

    public boolean isSensor() {
        return this.name().contains("SENSOR");
    }
}