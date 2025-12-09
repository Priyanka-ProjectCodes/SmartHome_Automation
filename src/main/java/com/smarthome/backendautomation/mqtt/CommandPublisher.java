package com.smarthome.backendautomation.mqtt;


import com.smarthome.backendautomation.command.DeviceCommand;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Component;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class CommandPublisher {

    private final MessageChannel mqttOutboundChannel;  // From MqttConfig
    private final ObjectMapper mapper;

    public void publishCommand(DeviceCommand command) {
        try {
            System.out.println("PUBLISHING>>>>");
            System.out.println("PUBLISHING MQTT COMMAND → Device " + command.getDevice().getId());
            // ---- 1. Construct final device payload ----
            Map<String, Object> payload = new HashMap<>();
            payload.put("commandType", command.getCommandType());
            payload.put("correlationId", command.getCorrelationId());
            payload.put("timestamp", System.currentTimeMillis()); // recommended
            // Convert stored JSON to Map safely
            Map<String, Object> payloadMap = Collections.emptyMap();
            if (command.getPayloadJson() != null && !command.getPayloadJson().isBlank()) {
                payloadMap = mapper.readValue(
                        command.getPayloadJson(),
                        new TypeReference<Map<String, Object>>() {}
                );
            }
            payload.put("payload", payloadMap);
            // ---- 2. Define topic ----
            String topic = "device/" + command.getDevice().getId() + "/command";
            String json = mapper.writeValueAsString(payload);
            System.out.println("Payload = " + json);

            // ---- 3. Build MQTT Message ----
            Message<String> message = MessageBuilder
                    .withPayload(mapper.writeValueAsString(payload))
                    .setHeader("mqtt_topic", topic)
                    .setHeader("mqtt_qos", 0)    //1           // ensuring delivery
                    .setHeader("mqtt_retained", false)      // commands should NOT be retained
                    .build();

            // ---- 4. Send ----
            mqttOutboundChannel.send(message);
            System.out.println("MQTT COMMAND SENT ✔");
        } catch (Exception ex) {
            throw new RuntimeException("Failed to publish MQTT command", ex);
        }
    }
}

