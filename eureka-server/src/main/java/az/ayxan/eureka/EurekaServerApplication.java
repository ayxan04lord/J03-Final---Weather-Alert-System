package az.ayxan.eureka;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;

/**
 * Eureka Server - Service Discovery və Service Registry
 * 
 * Mikroservislərin bir-birini tapması və kommunikasiya etməsi üçün 
 * mərkəzi registry servisi.
 * 
 * @EnableEurekaServer annotation-u bu tətbiqi Eureka Server-ə çevirir
 */
@SpringBootApplication
@EnableEurekaServer
public class EurekaServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(EurekaServerApplication.class, args);
    }

}
