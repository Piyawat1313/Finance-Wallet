package com.yourapp.wallet.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;
 
import java.util.List;

@Configuration
public class CorsConfig {
    
    @Bean
    public CorsFilter corsFilter() {
        CorsConfiguration config = new CorsConfiguration();

        // อนุญาติ fronend รันบน port 3000
        config.setAllowedOrigins(List.of("http://localhost:5173"));

        // อนุญาต Http methods ที่ใช้
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));

        // อนุญาต Headers ทั้งหมด รวมถึง Authorization
        config.setAllowedHeaders(List.of("*"));

        // อนุญาติส่ง Cookie / Auth header
        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);

        return new CorsFilter(source);
    }
}
