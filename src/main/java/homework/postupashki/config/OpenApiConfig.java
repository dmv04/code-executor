package homework.postupashki.config;

import io.swagger.v3.oas.models.OpenAPI;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;

@Configuration
public class OpenApiConfig {

    @Bean
    public GroupedOpenApi yamlApiGroup() {
        return GroupedOpenApi.builder()
                .group("yaml-api")
                .packagesToScan("homework.postupashki.controller")
                .addOpenApiCustomizer(openApiCustomizer())
                .build();
    }

    @Bean
    public OpenApiCustomizer openApiCustomizer() {
        return openApi -> {
            try {
                ObjectMapper yamlMapper = new ObjectMapper(new YAMLFactory());
                OpenAPI yamlOpenApi = yamlMapper.readValue(
                        new ClassPathResource("openapi.yml").getInputStream(),
                        OpenAPI.class);

                if (yamlOpenApi.getInfo() != null) {
                    openApi.setInfo(yamlOpenApi.getInfo());
                }
                if (yamlOpenApi.getPaths() != null) {
                    yamlOpenApi.getPaths().forEach(openApi.getPaths()::addPathItem);
                }
            } catch (Exception e) {
                throw new RuntimeException("Failed to load openapi.yml", e);
            }
        };
    }
}
