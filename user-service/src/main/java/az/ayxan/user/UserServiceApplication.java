package az.ayxan.user;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * User Service - İstifadəçi idarəsi və JWT Authentication
 * 
 * Bu mikroservis istifadəçi qeydiyyatı, login və 
 * JWT token generation üçün məsuliyyət daşıyır.
 * 
 * @EnableDiscoveryClient - Eureka Server-ə qeydiyyatdan keçir
 */
@SpringBootApplication
@EnableDiscoveryClient
public class UserServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(UserServiceApplication.class, args);
    }

}
