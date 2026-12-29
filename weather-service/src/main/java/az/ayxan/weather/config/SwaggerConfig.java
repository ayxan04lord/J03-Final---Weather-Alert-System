package az.ayxan.weather.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Swagger / OpenAPI konfiqurasiyası
 */
@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Weather Service API")
                        .description("Weather Alert System - Hava məlumatı və şəhər idarəsi")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Ayxan")
                                .email("ayxan@example.com")));
    }
}
