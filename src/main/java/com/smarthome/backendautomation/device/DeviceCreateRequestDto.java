package com.smarthome.backendautomation.device;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DeviceCreateRequestDto {

    private String name;
    private String type;   // Enum as string
}