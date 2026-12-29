package az.ayxan.gateway.filter;

import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

/**
 * Global Logging Filter
 * 
 * Gateway-dən keçən bütün request-ləri loglayır.
 * Request path, method və target URI məlumatlarını göstərir.
 * 
 * GlobalFilter - bütün route-larda işləyir
 * Ordered.HIGHEST_PRECEDENCE - ən yüksək prioritet (ilk işləyən filter)
 */
@Component
@Slf4j
public class LoggingGlobalFilter implements GlobalFilter, Ordered {

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String path = exchange.getRequest().getPath().value();
        String method = exchange.getRequest().getMethod().toString();
        
        log.info("▶ Gateway Request: {} {}", method, path);
        
        // Request-i növbəti filter-ə göndərir
        return chain.filter(exchange)
                .doOnSuccess(aVoid -> {
                    int statusCode = exchange.getResponse().getStatusCode() != null 
                            ? exchange.getResponse().getStatusCode().value() 
                            : 0;
                    log.info("◀ Gateway Response: {} {} - Status: {}", method, path, statusCode);
                })
                .doOnError(error -> {
                    log.error("✖ Gateway Error: {} {} - Error: {}", method, path, error.getMessage());
                });
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE;
    }
}
