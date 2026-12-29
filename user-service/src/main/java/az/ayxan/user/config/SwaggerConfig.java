package az.ayxan.user.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Swagger / OpenAPI konfiqurasiyası
 *
 * Bu sinif Swagger UI üçün API sənədləşməsini konfiqurasiya edir.
 * JWT token ilə qorunan endpoint-lər üçün "Authorize" düyməsi əlavə edir.
 */
@Configuration
public class SwaggerConfig {

    private static final String SECURITY_SCHEME_NAME = "bearerAuth";

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("User Service API")
                        .description("Weather Alert System - İstifadəçi idarəsi və JWT Authentication")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Ayxan")
                                .email("ayxan@example.com")))
                // JWT üçün security scheme
                .addSecurityItem(new SecurityRequirement()
                        .addList(SECURITY_SCHEME_NAME))
                .components(new Components()
                        .addSecuritySchemes(SECURITY_SCHEME_NAME,
                                new SecurityScheme()
                                        .name(SECURITY_SCHEME_NAME)
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                                        .description("JWT token daxil edin: Bearer {token}")));
    }
}
