package com.nexaracertificaterenewaldashboard.api.config;

import com.nexaracertificaterenewaldashboard.api.support.ApiSupport;
import java.util.ArrayList;
import java.util.List;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/** FRONTEND_URL is allowed; in development any localhost port is too (the frontend dev server moves when its port is busy). */
@Configuration
public class CorsConfig implements WebMvcConfigurer {
  @Override
  public void addCorsMappings(CorsRegistry registry) {
    List<String> origins = new ArrayList<>(List.of(ApiSupport.env("FRONTEND_URL", "http://localhost:5173")));
    if (!ApiSupport.isProduction()) {
      origins.add("http://localhost:*");
      origins.add("http://127.0.0.1:*");
    }
    registry.addMapping("/**")
        .allowedOriginPatterns(origins.toArray(new String[0]))
        .allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
        .allowedHeaders("*")
        .exposedHeaders("X-Data-Source", "X-Total-Count", "X-Page", "X-Page-Size", "X-Total-Pages")
        .allowCredentials(true);
  }
}
