package com.smarthome.backendautomation.command;
import lombok.*;
import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CommandRequestDto {
    private Long deviceId;
    private String commandType;
    private Map<String, Object> payload;
    private String issuedBy;  // USER
}