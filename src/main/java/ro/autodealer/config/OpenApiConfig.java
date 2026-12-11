package ro.autodealer.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI autoDealerOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("AutoDealer 360 - Showroom, Sales & Test Drive API")
                        .version("1.0.0")
                        .description("Professional Spring Boot REST API for managing automotive showroom inventory, "
                                + "optional car features, customers, sales advisors, test-drive bookings, "
                                + "sale contracts, and financial analytics.")
                        .contact(new Contact()
                                .name("AutoDealer 360")
                                .email("contact@autodealer360.ro"))
                        .license(new License()
                                .name("MIT Academic License")));
    }
}
