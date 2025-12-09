package com.smarthome.backendautomation.config;


import lombok.RequiredArgsConstructor;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.integration.annotation.ServiceActivator;
import org.springframework.integration.channel.DirectChannel;
import org.springframework.integration.config.EnableIntegration;
import org.springframework.integration.core.MessageProducer;
import org.springframework.integration.mqtt.core.DefaultMqttPahoClientFactory;
import org.springframework.integration.mqtt.core.MqttPahoClientFactory;
import org.springframework.integration.mqtt.outbound.MqttPahoMessageHandler;
import org.springframework.integration.mqtt.inbound.MqttPahoMessageDrivenChannelAdapter;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.MessageHandler;

@Configuration
@EnableIntegration
@RequiredArgsConstructor
public class MqttConfig {


    private static final String MQTT_URL = "tcp://test.mosquitto.org:1883";
    private static final String CLIENT_OUT = "home-backend-publisher";
    private static final String CLIENT_IN = "home-backend-subscriber";


    @Bean
    public MqttPahoClientFactory mqttClientFactory() {
        System.out.println(">>> MqttConfig LOADED <<<");

        DefaultMqttPahoClientFactory factory = new DefaultMqttPahoClientFactory();
        MqttConnectOptions options = new MqttConnectOptions();
        options.setServerURIs(new String[]{MQTT_URL});
        options.setCleanSession(true);
        factory.setConnectionOptions(options);
        return factory;
    }

    // OUTBOUND CHANNEL (Publisher)
    @Bean
    public MessageChannel mqttOutboundChannel() {
        return new DirectChannel();
    }

    @Bean
    @ServiceActivator(inputChannel = "mqttOutboundChannel")
    public MessageHandler mqttOutbound() {
        MqttPahoMessageHandler handler =
                new MqttPahoMessageHandler(CLIENT_OUT, mqttClientFactory());
        handler.setAsync(true);
        handler.setDefaultQos(1);
        handler.setDefaultTopic("default/topic");
        return handler;
    }



        // INBOUND CHANNEL (Subscriber)
    @Bean
    public MessageChannel mqttInboundChannel() {
        return new DirectChannel();
    }

    @Bean
    public MessageProducer mqttInbound() {
        System.out.println("🔥 MQTT INBOUND BEAN CREATED");
        String topic = "device/+/status/update";

        MqttPahoMessageDrivenChannelAdapter adapter =
                new MqttPahoMessageDrivenChannelAdapter(
                        CLIENT_IN,
                        mqttClientFactory(),
                        topic
                );
        adapter.setQos(1);
        adapter.setCompletionTimeout(5000);
        adapter.setOutputChannel(mqttInboundChannel());

//        adapter.setOutputChannel(msg -> {
//            System.out.println("🔥 BEFORE LISTENER: " + msg.getPayload());
//        });
        return adapter;
    }
}
