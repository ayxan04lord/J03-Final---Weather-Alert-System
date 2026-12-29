package az.ayxan.gateway.config;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsWebFilter;
import org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.Collections;

/**
 * Gateway konfiqurasiya sinfi
 * 
 * Route-ları və CORS siyasətini Java kodu ilə konfiqurasiya edir.
 * application.yml-dəki konfiqurasiyaya alternativdir.
 */
@Configuration
public class GatewayConfig {

    /**
     * CORS filter
     * 
     * Cross-Origin Resource Sharing - fərqli domain-lərdən 
     * API-yə müraciət etməyə icazə verir.
     */
    @Bean
    public CorsWebFilter corsWebFilter() {
        CorsConfiguration corsConfig = new CorsConfiguration();
        corsConfig.setAllowedOrigins(Collections.singletonList("*"));
        corsConfig.setMaxAge(3600L);
        corsConfig.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        corsConfig.addAllowedHeader("*");
        
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", corsConfig);
        
        return new CorsWebFilter(source);
    }

    /**
     * Əlavə route-lar (istəyə bağlı)
     * 
     * application.yml-dəki route-lara əlavə olaraq
     * Java kodu ilə də route təyin edə bilərik.
     */
    @Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
        return builder.routes()
                // Eureka Dashboard-a yönləndirmə (development üçün)
                .route("eureka-server", r -> r
                        .path("/eureka/**")
                        .uri("http://localhost:8761"))
                .build();
    }
}
