package com.smarthome.backendautomation.deviceSimulator;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.eclipse.paho.client.mqttv3.*;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class DeviceSimulator {

    private static final String BROKER = "tcp://test.mosquitto.org:1883";
    private static final String STATUS_TOPIC = "device/%d/status/update";
    private static final String CMD_TOPIC = "device/%d/command";

    private final int deviceId;
    private final ObjectMapper mapper = new ObjectMapper();
    private MqttClient client;
    private String lastCorrelationId;


    // internal device state
    private Map<String, Object> state = new HashMap<>();

    public DeviceSimulator(int deviceId) {
        this.deviceId = deviceId;
    }


    public void start() throws Exception {

        client = new MqttClient(BROKER, "DeviceSim-" + deviceId);

        MqttConnectOptions options = new MqttConnectOptions();
        options.setAutomaticReconnect(true);
        options.setCleanSession(true);

        client.connect(options);
        System.out.println("[DEVICE " + deviceId + "] Connected to broker");

        // Subscribe to commands
        String subscribeTopic = String.format(CMD_TOPIC, deviceId);
        client.subscribe(subscribeTopic, (topic, msg) -> onCommand(msg));

        System.out.println("[DEVICE " + deviceId + "] Listening on: " + subscribeTopic);
    }


    // ------------------------------------------------------------
    // HANDLE COMMAND FROM BACKEND
    // ------------------------------------------------------------
    private void onCommand(MqttMessage message) {
        try {
            String payload = new String(message.getPayload());
            System.out.println("[DEVICE " + deviceId + "] Received command → " + payload);

            Map<String, Object> json = mapper.readValue(payload,
                    new TypeReference<Map<String, Object>>() {});

            String commandType = (String) json.get("commandType");
            Map<String, Object> payloadMap = (Map<String, Object>) json.get("payload");
            lastCorrelationId = (String) json.get("correlationId");
            if (lastCorrelationId == null) {
                System.out.println("❌ ERROR: correlationId missing in command");
            }

            // execute logic
            processCommand(commandType, payloadMap);

            // publish updated status
            publishStatus(true);

        } catch (Exception e) {
            e.printStackTrace();
            publishStatus(false);
        }
    }


    // ------------------------------------------------------------
    // SIMULATE DEVICE LOGIC
    // ------------------------------------------------------------
    private void processCommand(String commandType, Map<String, Object> payload) throws Exception {

        switch (commandType) {

            case "TURN_ON":
                state.put("power", "ON");
                break;

            case "TURN_OFF":
                state.put("power", "OFF");
                break;

            case "SET_STATE":
                if (payload != null) {
                    // Apply all key/value pairs dynamically
                    for (Map.Entry<String, Object> entry : payload.entrySet()) {
                        state.put(entry.getKey(), entry.getValue());
                    }
                }
                break;

            default:
                if (payload != null) {
                    System.out.println(
                            "[DEVICE " + deviceId + "] Executing custom command: " + commandType
                    );

                    // Apply all fields generically
                    for (Map.Entry<String, Object> entry : payload.entrySet()) {
                        state.put(entry.getKey(), entry.getValue());
                    }

                } else {
                    System.out.println("[DEVICE " + deviceId + "] Unknown command!");
                }
        }

        Thread.sleep(300);
    }


        // ------------------------------------------------------------
    // PUBLISH STATUS UPDATE BACK TO BACKEND
    // ------------------------------------------------------------
    private void publishStatus(boolean success) {
        try {
            Map<String, Object> msg = new HashMap<>();
            msg.put("deviceId", deviceId);
            msg.put("state", new HashMap<>(state));
            msg.put("updatedBy", "DEVICE");
            msg.put("correlationId", lastCorrelationId);  // ✔ ADDED
            msg.put("success", success);

            String json = mapper.writeValueAsString(msg);

            String topic = String.format(STATUS_TOPIC, deviceId);
            client.publish(topic, json.getBytes(), 1, false);

            System.out.println("[DEVICE " + deviceId + "] Status sent → " + json);
        }catch (Exception ex) {
            ex.printStackTrace();
        }
    }


    public static void main(String[] args) throws Exception {
        DeviceSimulator sim = new DeviceSimulator(1);
        DeviceSimulator sim1 = new DeviceSimulator(2);
        sim.start();
        sim1.start();

        // keep app alive
        Thread.sleep(Long.MAX_VALUE);
    }
}
