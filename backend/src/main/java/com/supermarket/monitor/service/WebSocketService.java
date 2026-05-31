package com.supermarket.monitor.service;

import com.supermarket.monitor.dto.WebSocketMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class WebSocketService {

    private final SimpMessagingTemplate messagingTemplate;

    public void sendSensorData(Object payload) {
        messagingTemplate.convertAndSend("/topic/sensor-data",
                WebSocketMessage.builder().type("SENSOR_DATA").payload(payload).build());
    }

    public void sendAlarm(Object payload) {
        messagingTemplate.convertAndSend("/topic/alarm",
                WebSocketMessage.builder().type("ALARM").payload(payload).build());
    }

    public void sendDispatch(Object payload) {
        messagingTemplate.convertAndSend("/topic/dispatch",
                WebSocketMessage.builder().type("DISPATCH_UPDATE").payload(payload).build());
    }

    public void sendBroadcast(Object payload) {
        messagingTemplate.convertAndSend("/topic/broadcast",
                WebSocketMessage.builder().type("BROADCAST").payload(payload).build());
    }

    public void sendSlipRisk(Object payload) {
        messagingTemplate.convertAndSend("/topic/slip-risk",
                WebSocketMessage.builder().type("SLIP_RISK").payload(payload).build());
    }
}
