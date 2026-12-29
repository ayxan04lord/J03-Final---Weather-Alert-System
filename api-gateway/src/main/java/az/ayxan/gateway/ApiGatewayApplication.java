package az.ayxan.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * API Gateway - Mikroservislərə vahid giriş nöqtəsi
 * 
 * Bu gateway bütün client request-lərini qəbul edib
 * müvafiq mikroservisə yönləndirir.
 * 
 * @EnableDiscoveryClient - Eureka Server-ə qeydiyyatdan keçir
 */
@SpringBootApplication
@EnableDiscoveryClient
public class ApiGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(ApiGatewayApplication.class, args);
    }

}
