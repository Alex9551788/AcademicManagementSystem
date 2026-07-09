package com.wan.ems.web;

import com.wan.ems.mqtt.MqttMessagingService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/mqtt")
public class MqttController {
    private final MqttMessagingService mqtt;

    public MqttController(MqttMessagingService mqtt) {
        this.mqtt = mqtt;
    }

    @GetMapping("/status")
    public Map<String, Object> status() {
        return mqtt.status();
    }

    @PostMapping("/publish")
    public Map<String, Object> publish(@RequestBody PublishRequest request) {
        mqtt.publish(request.topic(), request.message());
        return mqtt.status();
    }

    public record PublishRequest(String topic, String message) {
    }
}
