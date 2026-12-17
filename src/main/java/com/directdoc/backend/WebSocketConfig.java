package com.directdoc.backend;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.*;

@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {

    private final CallSocketHandler handler;

    public WebSocketConfig(CallSocketHandler handler) {
        this.handler = handler;
    }

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        // 5175 is the doctor portal. Add the patient portal's address later.
        registry.addHandler(handler, "/ws/doctor", "/ws/patient")
                .setAllowedOrigins("http://localhost:5175", "http://localhost:5176");
    }
}