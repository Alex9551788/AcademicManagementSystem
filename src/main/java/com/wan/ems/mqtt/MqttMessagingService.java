package com.wan.ems.mqtt;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.eclipse.paho.client.mqttv3.*;
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentLinkedDeque;

@Service
public class MqttMessagingService {
    private final ObjectMapper objectMapper;
    private final boolean enabled;
    private final String broker;
    private final String clientId;
    private final String subscribeTopic;
    private final String eventTopic;
    private final Deque<Map<String, Object>> receivedMessages = new ConcurrentLinkedDeque<>();
    private volatile MqttClient client;
    private volatile String lastError = "";

    public MqttMessagingService(
            ObjectMapper objectMapper,
            @Value("${app.mqtt.enabled:true}") boolean enabled,
            @Value("${app.mqtt.broker:tcp://localhost:1883}") String broker,
            @Value("${app.mqtt.client-id:academic-management-server}") String clientId,
            @Value("${app.mqtt.subscribe-topic:academic/command/#}") String subscribeTopic,
            @Value("${app.mqtt.event-topic:academic/events}") String eventTopic) {
        this.objectMapper = objectMapper;
        this.enabled = enabled;
        this.broker = broker;
        this.clientId = clientId + "-" + UUID.randomUUID().toString().substring(0, 8);
        this.subscribeTopic = subscribeTopic;
        this.eventTopic = eventTopic;
    }

    @PostConstruct
    public void start() {
        if (!enabled) {
            return;
        }
        try {
            client = new MqttClient(broker, clientId, new MemoryPersistence());
            MqttConnectOptions options = new MqttConnectOptions();
            options.setAutomaticReconnect(true);
            options.setCleanSession(true);
            options.setConnectionTimeout(5);
            client.setCallback(new MqttCallbackExtended() {
                @Override
                public void connectComplete(boolean reconnect, String serverURI) {
                    try {
                        client.subscribe(subscribeTopic, 1);
                        lastError = "";
                    } catch (MqttException e) {
                        lastError = e.getMessage();
                    }
                }

                @Override public void connectionLost(Throwable cause) {
                    lastError = cause == null ? "连接中断" : cause.getMessage();
                }

                @Override public void messageArrived(String topic, MqttMessage message) {
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("time", LocalDateTime.now().toString());
                    item.put("topic", topic);
                    item.put("payload", new String(message.getPayload(), StandardCharsets.UTF_8));
                    receivedMessages.addFirst(item);
                    while (receivedMessages.size() > 50) {
                        receivedMessages.removeLast();
                    }
                }

                @Override public void deliveryComplete(IMqttDeliveryToken token) {
                }
            });
            client.connect(options);
        } catch (MqttException e) {
            lastError = e.getMessage();
        }
    }

    public void publishEntityEvent(String action, String entity, Object id, String operator) {
        Map<String, Object> event = new LinkedHashMap<>();
        event.put("time", LocalDateTime.now().toString());
        event.put("action", action);
        event.put("entity", entity);
        event.put("id", id);
        event.put("operator", operator);
        publish(eventTopic, event);
    }

    public void publish(String topic, Object payload) {
        if (client == null || !client.isConnected()) {
            lastError = "MQTT Broker 未连接";
            return;
        }
        try {
            byte[] bytes = payload instanceof String
                    ? payload.toString().getBytes(StandardCharsets.UTF_8)
                    : objectMapper.writeValueAsBytes(payload);
            client.publish(topic, bytes, 1, false);
            lastError = "";
        } catch (MqttException | JacksonException e) {
            lastError = e.getMessage();
        }
    }

    public Map<String, Object> status() {
        return Map.of(
                "enabled", enabled,
                "connected", client != null && client.isConnected(),
                "broker", broker,
                "clientId", clientId,
                "subscribeTopic", subscribeTopic,
                "eventTopic", eventTopic,
                "lastError", lastError == null ? "" : lastError,
                "messages", List.copyOf(receivedMessages));
    }

    @PreDestroy
    public void stop() {
        if (client != null) {
            try {
                if (client.isConnected()) {
                    client.disconnect();
                }
                client.close();
            } catch (MqttException ignored) {
            }
        }
    }
}
