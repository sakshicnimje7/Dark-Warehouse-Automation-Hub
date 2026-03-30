package com.warehouse.hub.service;

import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
public class RealtimeOpsStreamService {

    private final CopyOnWriteArrayList<SseEmitter> emitters = new CopyOnWriteArrayList<>();

    public SseEmitter subscribe() {
        SseEmitter emitter = new SseEmitter(0L);
        emitters.add(emitter);

        emitter.onCompletion(() -> emitters.remove(emitter));
        emitter.onTimeout(() -> emitters.remove(emitter));
        emitter.onError(ex -> emitters.remove(emitter));

        sendHeartbeat(emitter);
        return emitter;
    }

    public void publish(String stage, String action, Object payload) {
        Map<String, Object> event = new LinkedHashMap<>();
        event.put("timestamp", Instant.now().toString());
        event.put("stage", stage);
        event.put("action", action);
        event.put("payload", payload);

        for (SseEmitter emitter : emitters) {
            try {
                emitter.send(SseEmitter.event().name("ewm-event").data(event));
            } catch (IOException ex) {
                emitters.remove(emitter);
            }
        }
    }

    private void sendHeartbeat(SseEmitter emitter) {
        try {
            Map<String, Object> heartbeat = new LinkedHashMap<>();
            heartbeat.put("timestamp", Instant.now().toString());
            heartbeat.put("stage", "SYSTEM");
            heartbeat.put("action", "STREAM_CONNECTED");
            heartbeat.put("payload", "Realtime EWM stream active");
            emitter.send(SseEmitter.event().name("ewm-event").data(heartbeat));
        } catch (IOException ex) {
            emitters.remove(emitter);
        }
    }
}
