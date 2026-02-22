package auca.ac.rw.restfullApiAssignment.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenAPIConfig {

    @Bean
    public OpenAPI productApiCustomConfig() {
        return new OpenAPI()
                .info(new Info().title("Advanced E-commerce API")
                        .description("RESTful API for an Advanced E-commerce Product Management System.")
                        .version("v1.0.0")
                        .contact(new Contact().name("Backend Developer").email("developer@example.com")));
    }
}
