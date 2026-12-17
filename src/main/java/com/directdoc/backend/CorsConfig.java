
package com.directdoc.backend;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class CorsConfig {

    @Bean
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping("/**")
                        .allowedOrigins(
                                "http://localhost:5173",
                                "http://localhost:5174",
                                "http://localhost:5175",
                                "http://localhost:5176",
                                "http://localhost:3000",

                                "https://resonant-rabanadas-4e3b2c.netlify.app",
                                "https://endearing-paprenjak-2ee0fa.netlify.app",
                                "https://idyllic-tarsier-17e632.netlify.app",
                                "https://idyllic-treacle-fa14f6.netlify.app"
                        )
                        .allowedMethods(
                                "GET", "POST", "PUT",
                                "DELETE", "PATCH", "OPTIONS"
                        )
                        .allowedHeaders("*");
            }
        };
    }
}
