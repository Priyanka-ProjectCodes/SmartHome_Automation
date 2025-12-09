package com.smarthome.backendautomation.mqtt;


import com.google.gson.Gson;
import com.smarthome.backendautomation.command.CommandService;
import com.smarthome.backendautomation.deviceStatus.DeviceStatusDto;
import com.smarthome.backendautomation.deviceStatus.DeviceStatusService;
import lombok.RequiredArgsConstructor;
import org.springframework.integration.annotation.ServiceActivator;
import org.springframework.messaging.Message;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
//
//@Service
//@RequiredArgsConstructor
//public class ResponseListener {
//
//    @ServiceActivator(inputChannel = "mqttInboundChannel")
//    public void handleMessage(Message<?> message) {
//
//        System.out.println("🔥 LISTENER TRIGGERED!");
//
//        System.out.println("Topic = " + message.getHeaders().get("mqtt_receivedTopic"));
//        System.out.println("Payload = " + message.getPayload());
//    }
//}

@Component
@RequiredArgsConstructor
public class ResponseListener {

    private final DeviceStatusService deviceStatusService;
    private final CommandService commandService;

    @ServiceActivator(inputChannel = "mqttInboundChannel")
    public void handleMessage(Message<?> message) {

        String topic = (String) message.getHeaders().get("mqtt_receivedTopic");
        String payload = message.getPayload().toString();

        System.out.println("Received MQTT → " + topic + " : " + payload);

        // ------------ 1. Convert Payload Safely  ------------
        Map<String, Object> map;
        try {
            map = new Gson().fromJson(payload, Map.class);
        } catch (Exception e) {
            System.err.println("Invalid MQTT JSON payload: " + payload);
            return;
        }

        if (map == null) {
            System.err.println("Null payload received");
            return;
        }

        // ------------ 2. Extract Required Fields ------------
        String correlationId = (String) map.get("correlationId");
        Boolean success = (Boolean) map.get("success");
        Map<String, Object> newState = (Map<String, Object>) map.get("state");

        if (newState == null) newState = new HashMap<>();

        // ------------ 3. Extract Device ID From Topic ------------
        // Expected: device/{id}/response
        Long deviceId;
        try {
            deviceId = Long.parseLong(topic.split("/")[1]);
        } catch (Exception e) {
            System.err.println("Invalid MQTT topic format: " + topic);
            return;
        }

        // ------------ 4. Update Command Status ------------
        if (correlationId != null) {
            commandService.updateCommandExecution(
                    correlationId,
                    success != null ? success : false,
                    null
            );
        }

        System.out.println("Listening.......");
        // ------------ 5. Update Device Status ------------
        DeviceStatusDto dto = new DeviceStatusDto();
        dto.setDeviceId(deviceId);
        dto.setState(newState);
        dto.setUpdatedBy("DEVICE");  // who updated the state
        dto.setStatusType("AUTO");   // or sensor/actuator, based on design

        deviceStatusService.updateStatus(dto);
    }
}
