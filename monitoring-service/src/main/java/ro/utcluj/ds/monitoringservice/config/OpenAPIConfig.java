package ro.utcluj.ds.monitoringservice.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenAPIConfig {

    @Bean
    public OpenAPI monitoringOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Monitoring & Data Collection Microservice API")
                        .description("REST API for Energy Consumption Monitoring, Hourly Aggregations, and Sensor Data Processing")
                        .version("2.0"));
    }
}
