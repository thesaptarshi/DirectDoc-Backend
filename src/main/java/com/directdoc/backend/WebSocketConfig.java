
package com.directdoc.backend;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {

    private final CallSocketHandler handler;

    public WebSocketConfig(CallSocketHandler handler) {
        this.handler = handler;
    }

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {

        registry.addHandler(handler, "/ws/doctor", "/ws/patient")
                .setAllowedOrigins(
                        "http://localhost:5175",
                        "http://localhost:5176",

                        "https://resonant-rabanadas-4e3b2c.netlify.app",
                        "https://endearing-paprenjak-2ee0fa.netlify.app",
                        "https://idyllic-tarsier-17e632.netlify.app",
                        "https://idyllic-treacle-fa14f6.netlify.app"
                );
    }
}
