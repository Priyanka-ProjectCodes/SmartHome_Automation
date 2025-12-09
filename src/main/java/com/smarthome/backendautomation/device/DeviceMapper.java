package com.smarthome.backendautomation.device;

import com.smarthome.backendautomation.enumTypes.DeviceType;
import org.springframework.stereotype.Component;

@Component
public class DeviceMapper {

    public DeviceDto toDto(Device device) {
        if (device == null) return null;

        return DeviceDto.builder()
                .id(device.getId())
                .name(device.getName())
                .type(device.getType().name())
                .online(device.getOnline())
                .lastSeen(device.getLastSeen())
                .createdAt(device.getCreatedAt())
                .updatedAt(device.getUpdatedAt())
                .build();
    }

    public Device fromCreateDto(DeviceCreateRequestDto dto) {
        if (dto == null) return null;

        return Device.builder()
                .name(dto.getName())
                .type(DeviceType.valueOf(dto.getType().toUpperCase()))
                .build();
    }
}
