package az.ayxan.alert;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Alert Service - Hava xəbərdarlığı qaydaları və bildirişlər
 *
 * - AlertRule: istifadəçi tərəfindən yaradılmış xəbərdarlıq qaydaları
 * - Scheduler: hər 5 dəqiqədə qaydaları yoxlayır
 * - Feign Client: Weather Service-dən hava məlumatı alır
 * - RabbitMQ: şərt ödənəndə Notification Service-ə mesaj göndərir
 */
@SpringBootApplication
@EnableDiscoveryClient
@EnableFeignClients
@EnableScheduling
public class AlertServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(AlertServiceApplication.class, args);
    }
}
