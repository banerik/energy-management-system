package ro.utcluj.ds.deviceservice.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenAPIConfig {

    @Bean
    public OpenAPI deviceServiceOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Device Management Microservice API")
                        .description("REST API for Smart Energy Metering Device Management - Distributed Systems Assignment 1")
                        .version("1.0"));
    }
}
